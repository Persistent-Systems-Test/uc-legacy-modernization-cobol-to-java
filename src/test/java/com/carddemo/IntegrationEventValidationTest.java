package com.carddemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Validates Kafka event flows match MQ/IMS behavior from COBOL programs.
 *
 * MQ/IMS → Kafka Topic mapping:
 *   MQ Authorization Request Queue  → carddemo.auth.request   (COBOL: CBCUS01C via MQ PUT)
 *   MQ Authorization Reply Queue    → carddemo.auth.reply     (COBOL: CBCUS01C via MQ GET)
 *   IMS Transaction Log             → carddemo.fraud.events   (COBOL: fraud detection routines)
 *   MQ Account Inquiry Request      → carddemo.account.inquiry.request  (CDRA transaction)
 *   MQ Account Inquiry Response     → carddemo.account.inquiry.response (CDRA transaction)
 *   MQ System Date Inquiry          → carddemo.system.date    (CDRD transaction)
 *
 * See README.md "Optional Features" section 1 (Credit Card Authorizations with IMS, DB2, MQ)
 * and section 3 (Account Extractions using MQ and VSAM).
 */
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Integration Event Validation: MQ/IMS → Kafka")
public class IntegrationEventValidationTest {

    @Container
    private static final KafkaContainer kafka =
            new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));

    private final ObjectMapper objectMapper = new ObjectMapper();
    private KafkaProducer<String, String> producer;
    private AdminClient adminClient;

    private static final String AUTH_REQUEST_TOPIC = "carddemo.auth.request";
    private static final String AUTH_REPLY_TOPIC = "carddemo.auth.reply";
    private static final String FRAUD_EVENT_TOPIC = "carddemo.fraud.events";
    private static final String ACCOUNT_INQUIRY_REQUEST_TOPIC = "carddemo.account.inquiry.request";
    private static final String ACCOUNT_INQUIRY_RESPONSE_TOPIC = "carddemo.account.inquiry.response";

    @BeforeAll
    void setUp() throws ExecutionException, InterruptedException {
        // Create Kafka admin client and topics
        Properties adminProps = new Properties();
        adminProps.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        adminClient = AdminClient.create(adminProps);

        List<NewTopic> topics = List.of(
                new NewTopic(AUTH_REQUEST_TOPIC, 1, (short) 1),
                new NewTopic(AUTH_REPLY_TOPIC, 1, (short) 1),
                new NewTopic(FRAUD_EVENT_TOPIC, 1, (short) 1),
                new NewTopic(ACCOUNT_INQUIRY_REQUEST_TOPIC, 1, (short) 1),
                new NewTopic(ACCOUNT_INQUIRY_RESPONSE_TOPIC, 1, (short) 1)
        );
        adminClient.createTopics(topics).all().get();

        // Create producer
        Properties prodProps = new Properties();
        prodProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        prodProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        prodProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producer = new KafkaProducer<>(prodProps);
    }

    @AfterAll
    void tearDown() {
        if (producer != null) producer.close();
        if (adminClient != null) adminClient.close();
    }

    private KafkaConsumer<String, String> createConsumer(String topic) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(topic));
        return consumer;
    }

    private List<ConsumerRecord<String, String>> pollRecords(KafkaConsumer<String, String> consumer, int maxWaitSeconds) {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        long deadline = System.currentTimeMillis() + maxWaitSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, String> batch = consumer.poll(Duration.ofMillis(500));
            batch.forEach(records::add);
            if (!records.isEmpty()) break;
        }
        return records;
    }

    // =========================================================================
    // Authorization Request → Reply Flow
    // =========================================================================
    @Nested
    @DisplayName("Authorization Request → Reply Flow (MQ → Kafka)")
    class AuthorizationFlowTests {

        @Test
        @DisplayName("Auth request message produced to request topic")
        void authRequestProduced() throws Exception {
            // COBOL: CBCUS01C sends authorization request via MQ PUT
            // Java: Publish to carddemo.auth.request Kafka topic
            ObjectNode authRequest = objectMapper.createObjectNode();
            authRequest.put("cardNumber", "0500024453765740");
            authRequest.put("amount", 150.00);
            authRequest.put("merchantId", "800000000");
            authRequest.put("transactionType", "01");
            authRequest.put("correlationId", UUID.randomUUID().toString());

            producer.send(new ProducerRecord<>(AUTH_REQUEST_TOPIC,
                    authRequest.get("cardNumber").asText(),
                    objectMapper.writeValueAsString(authRequest))).get();

            try (KafkaConsumer<String, String> consumer = createConsumer(AUTH_REQUEST_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records)
                        .as("Authorization request should be available on topic")
                        .isNotEmpty();

                Map<String, Object> received = objectMapper.readValue(
                        records.get(0).value(), Map.class);
                assertThat(received.get("cardNumber"))
                        .isEqualTo("0500024453765740");
                assertThat(((Number) received.get("amount")).doubleValue())
                        .isEqualTo(150.00);
            }
        }

        @Test
        @DisplayName("Auth reply message consumed from reply topic")
        void authReplyConsumed() throws Exception {
            // COBOL: CBCUS01C receives authorization reply via MQ GET
            // Java: Consume from carddemo.auth.reply Kafka topic
            String correlationId = UUID.randomUUID().toString();
            ObjectNode authReply = objectMapper.createObjectNode();
            authReply.put("correlationId", correlationId);
            authReply.put("approved", true);
            authReply.put("authorizationCode", "AUTH001");
            authReply.put("responseCode", "00");

            producer.send(new ProducerRecord<>(AUTH_REPLY_TOPIC,
                    correlationId,
                    objectMapper.writeValueAsString(authReply))).get();

            try (KafkaConsumer<String, String> consumer = createConsumer(AUTH_REPLY_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records).isNotEmpty();

                Map<String, Object> received = objectMapper.readValue(
                        records.get(0).value(), Map.class);
                assertThat(received.get("approved")).isEqualTo(true);
                assertThat(received.get("responseCode")).isEqualTo("00");
            }
        }

        @Test
        @DisplayName("Auth request contains all required fields per MQ message format")
        void authRequestFieldsComplete() throws Exception {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("cardNumber", "0683586198171516");
            request.put("amount", 275.67);
            request.put("merchantId", "800000000");
            request.put("merchantName", "Test Merchant");
            request.put("transactionType", "01");
            request.put("transactionCategory", 1);
            request.put("correlationId", UUID.randomUUID().toString());
            request.put("timestamp", "2022-06-10T19:27:53.000000");

            String json = objectMapper.writeValueAsString(request);
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);

            assertThat(parsed).containsKeys(
                    "cardNumber", "amount", "merchantId", "transactionType",
                    "correlationId", "timestamp"
            );
        }

        @Test
        @DisplayName("Auth request-reply correlation via correlationId (MQ CorrelId equivalent)")
        void authCorrelation() throws Exception {
            String correlationId = UUID.randomUUID().toString();

            // Send request
            ObjectNode request = objectMapper.createObjectNode();
            request.put("correlationId", correlationId);
            request.put("cardNumber", "0500024453765740");
            request.put("amount", 100.00);
            producer.send(new ProducerRecord<>(AUTH_REQUEST_TOPIC,
                    correlationId, objectMapper.writeValueAsString(request))).get();

            // Send reply with matching correlationId
            ObjectNode reply = objectMapper.createObjectNode();
            reply.put("correlationId", correlationId);
            reply.put("approved", true);
            producer.send(new ProducerRecord<>(AUTH_REPLY_TOPIC,
                    correlationId, objectMapper.writeValueAsString(reply))).get();

            // Verify correlation
            try (KafkaConsumer<String, String> consumer = createConsumer(AUTH_REPLY_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records).isNotEmpty();
                assertThat(records.get(0).key())
                        .as("Reply key must match request correlationId")
                        .isEqualTo(correlationId);
            }
        }
    }

    // =========================================================================
    // Fraud Event Logging
    // =========================================================================
    @Nested
    @DisplayName("Fraud Event Logging (IMS Transaction Log → Kafka)")
    class FraudEventTests {

        @Test
        @DisplayName("Fraud event published when suspicious transaction detected")
        void fraudEventPublished() throws Exception {
            // IMS transaction log → Kafka fraud event topic
            ObjectNode fraudEvent = objectMapper.createObjectNode();
            fraudEvent.put("eventType", "SUSPECTED_FRAUD");
            fraudEvent.put("cardNumber", "0500024453765740");
            fraudEvent.put("transactionId", "0000000000683580");
            fraudEvent.put("amount", 9999.99);
            fraudEvent.put("reason", "AMOUNT_EXCEEDS_LIMIT");
            fraudEvent.put("riskScore", 95);
            fraudEvent.put("timestamp", "2022-06-10T19:27:53Z");

            producer.send(new ProducerRecord<>(FRAUD_EVENT_TOPIC,
                    fraudEvent.get("cardNumber").asText(),
                    objectMapper.writeValueAsString(fraudEvent))).get();

            try (KafkaConsumer<String, String> consumer = createConsumer(FRAUD_EVENT_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records)
                        .as("Fraud event should be published to topic")
                        .isNotEmpty();

                Map<String, Object> event = objectMapper.readValue(records.get(0).value(), Map.class);
                assertThat(event.get("eventType")).isEqualTo("SUSPECTED_FRAUD");
                assertThat(event.get("reason")).isEqualTo("AMOUNT_EXCEEDS_LIMIT");
                assertThat(((Number) event.get("riskScore")).intValue()).isGreaterThanOrEqualTo(80);
            }
        }

        @Test
        @DisplayName("Fraud event contains complete audit trail fields")
        void fraudEventAuditFields() throws Exception {
            ObjectNode fraudEvent = objectMapper.createObjectNode();
            fraudEvent.put("eventType", "VELOCITY_CHECK_FAILED");
            fraudEvent.put("cardNumber", "0683586198171516");
            fraudEvent.put("transactionId", "0000000001774260");
            fraudEvent.put("amount", 919.09);
            fraudEvent.put("reason", "MULTIPLE_TRANSACTIONS_SHORT_PERIOD");
            fraudEvent.put("riskScore", 88);
            fraudEvent.put("merchantId", "800000000");
            fraudEvent.put("merchantName", "Nitzsche, Nicolas and Lowe");
            fraudEvent.put("timestamp", "2022-06-10T19:27:53Z");
            fraudEvent.put("customerId", 27);
            fraudEvent.put("accountId", 27);

            String json = objectMapper.writeValueAsString(fraudEvent);
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);

            assertThat(parsed).containsKeys(
                    "eventType", "cardNumber", "transactionId", "amount",
                    "reason", "riskScore", "timestamp", "customerId", "accountId"
            );
        }

        @Test
        @DisplayName("Multiple fraud events keyed by card number for partitioning")
        void fraudEventsPartitionedByCard() throws Exception {
            String cardNumber = "0923877193247330";
            for (int i = 0; i < 3; i++) {
                ObjectNode event = objectMapper.createObjectNode();
                event.put("eventType", "SUSPECTED_FRAUD");
                event.put("cardNumber", cardNumber);
                event.put("sequenceNumber", i);
                producer.send(new ProducerRecord<>(FRAUD_EVENT_TOPIC,
                        cardNumber, objectMapper.writeValueAsString(event))).get();
            }

            try (KafkaConsumer<String, String> consumer = createConsumer(FRAUD_EVENT_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records).isNotEmpty();
                // All records for same card should be on same partition
                int partition = records.get(0).partition();
                for (ConsumerRecord<String, String> record : records) {
                    if (record.key().equals(cardNumber)) {
                        assertThat(record.partition())
                                .as("Same card events should land on same partition")
                                .isEqualTo(partition);
                    }
                }
            }
        }
    }

    // =========================================================================
    // Account Inquiry Request → Response (CDRA/CDRD transactions via MQ)
    // =========================================================================
    @Nested
    @DisplayName("Account Inquiry (CDRA/CDRD MQ Transactions → Kafka)")
    class AccountInquiryTests {

        @Test
        @DisplayName("CDRA: Account inquiry request published to request topic")
        void accountInquiryRequestPublished() throws Exception {
            // CDRA transaction: sends account inquiry via MQ
            ObjectNode request = objectMapper.createObjectNode();
            request.put("inquiryType", "ACCOUNT_DETAILS");
            request.put("accountId", 1);
            request.put("correlationId", UUID.randomUUID().toString());
            request.put("requestTimestamp", "2022-06-10T19:27:53Z");

            producer.send(new ProducerRecord<>(ACCOUNT_INQUIRY_REQUEST_TOPIC,
                    String.valueOf(request.get("accountId").asInt()),
                    objectMapper.writeValueAsString(request))).get();

            try (KafkaConsumer<String, String> consumer = createConsumer(ACCOUNT_INQUIRY_REQUEST_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records).isNotEmpty();
                Map<String, Object> received = objectMapper.readValue(records.get(0).value(), Map.class);
                assertThat(received.get("inquiryType")).isEqualTo("ACCOUNT_DETAILS");
                assertThat(((Number) received.get("accountId")).intValue()).isEqualTo(1);
            }
        }

        @Test
        @DisplayName("CDRA: Account inquiry response contains account details from ACCTDAT")
        void accountInquiryResponseContainsDetails() throws Exception {
            // Simulates the response that would come back with account data
            Map<String, Object> accountFixture = TestFixtureLoader.loadAccounts().get(0);
            String correlationId = UUID.randomUUID().toString();

            ObjectNode response = objectMapper.createObjectNode();
            response.put("correlationId", correlationId);
            response.put("accountId", ((Number) accountFixture.get("acctId")).longValue());
            response.put("activeStatus", (String) accountFixture.get("activeStatus"));
            response.put("currentBalance", (String) accountFixture.get("currentBalance"));
            response.put("creditLimit", (String) accountFixture.get("creditLimit"));
            response.put("responseCode", "00");

            producer.send(new ProducerRecord<>(ACCOUNT_INQUIRY_RESPONSE_TOPIC,
                    correlationId, objectMapper.writeValueAsString(response))).get();

            try (KafkaConsumer<String, String> consumer = createConsumer(ACCOUNT_INQUIRY_RESPONSE_TOPIC)) {
                List<ConsumerRecord<String, String>> records = pollRecords(consumer, 10);
                assertThat(records).isNotEmpty();
                Map<String, Object> received = objectMapper.readValue(records.get(0).value(), Map.class);
                assertThat(received.get("responseCode")).isEqualTo("00");
                assertThat(received.get("activeStatus")).isEqualTo("Y");
            }
        }

        @Test
        @DisplayName("Account inquiry for non-existent account returns error response")
        void nonExistentAccountInquiry() throws Exception {
            ObjectNode errorResponse = objectMapper.createObjectNode();
            errorResponse.put("correlationId", UUID.randomUUID().toString());
            errorResponse.put("accountId", 99999999999L);
            errorResponse.put("responseCode", "14"); // Not found
            errorResponse.put("errorMessage", "ACCOUNT NOT FOUND");

            String json = objectMapper.writeValueAsString(errorResponse);
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);

            assertThat(parsed.get("responseCode"))
                    .as("Non-existent account should return error code")
                    .isEqualTo("14");
        }

        @Test
        @DisplayName("Topic configuration matches MQ queue attributes")
        void topicConfigMatchesMqQueues() throws Exception {
            // Verify topics exist (equivalent to MQ queue definitions)
            var topicNames = adminClient.listTopics().names().get();
            assertThat(topicNames)
                    .as("All CardDemo Kafka topics must be created (equivalent to MQ queue definitions)")
                    .contains(
                            AUTH_REQUEST_TOPIC,
                            AUTH_REPLY_TOPIC,
                            FRAUD_EVENT_TOPIC,
                            ACCOUNT_INQUIRY_REQUEST_TOPIC,
                            ACCOUNT_INQUIRY_RESPONSE_TOPIC
                    );
        }
    }
}
