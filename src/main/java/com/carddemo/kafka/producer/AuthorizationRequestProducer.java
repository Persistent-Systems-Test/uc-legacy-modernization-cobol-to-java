package com.carddemo.kafka.producer;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.carddemo.kafka.config.KafkaTopicConfig;
import com.carddemo.kafka.model.AuthorizationRequest;

/**
 * Produces authorization request events to {@code carddemo.auth.request}.
 * <p>
 * Replaces the MQ MQPUT call that external systems used to submit authorization
 * requests to the legacy COPAUA0C program. The legacy flow:
 * <ol>
 *   <li>External system places a message on the MQ request queue</li>
 *   <li>CICS START triggers COPAUA0C via MQTML trigger data</li>
 *   <li>COPAUA0C calls MQGET to retrieve the request</li>
 * </ol>
 * <p>
 * In the modernized flow, callers use this producer to publish authorization
 * requests. The Kafka Streams topology ({@code AuthorizationStreamTopology})
 * picks up the request and processes it, then publishes a reply to
 * {@code carddemo.auth.reply}.
 */
@Service
public class AuthorizationRequestProducer {

    private static final Logger log = LoggerFactory.getLogger(AuthorizationRequestProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthorizationRequestProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Sends an authorization request and returns the correlation ID.
     *
     * @param request the authorization request (cardNumber is used as the partition key)
     * @return correlationId that can be used to match the reply
     */
    public CompletableFuture<String> send(AuthorizationRequest request) {
        if (request.getCorrelationId() == null) {
            request.setCorrelationId(UUID.randomUUID().toString());
        }
        if (request.getRequestTimestamp() == null) {
            request.setRequestTimestamp(Instant.now());
        }

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_AUTH_REQUEST,
                request.getCardNumber(),
                request
        );
        record.headers().add(new RecordHeader("correlationId",
                request.getCorrelationId().getBytes()));
        record.headers().add(new RecordHeader("sourceProgram",
                "COPAUA0C".getBytes()));

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);
        return future.thenApply(result -> {
            log.info("Auth request sent: card={}, correlationId={}, partition={}, offset={}",
                    request.getCardNumber(),
                    request.getCorrelationId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return request.getCorrelationId();
        });
    }
}
