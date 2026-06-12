package com.carddemo.kafka.producer;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.carddemo.kafka.config.KafkaTopicConfig;
import com.carddemo.kafka.model.FraudEvent;

/**
 * Produces fraud detection events to {@code carddemo.auth.fraud}.
 * <p>
 * Replaces the synchronous DB2 INSERT into CARDDEMO.AUTHFRDS performed by
 * COPAUS2C.cbl. The legacy program was invoked via CICS LINK from COPAUS1C
 * (the pending auth detail view) when a user flagged or cleared fraud.
 * <p>
 * In the modernized architecture, fraud events are published asynchronously
 * to Kafka, allowing multiple downstream consumers (fraud analytics,
 * regulatory reporting, real-time alerting) to process them independently.
 */
@Service
public class FraudEventProducer {

    private static final Logger log = LoggerFactory.getLogger(FraudEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public FraudEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> send(FraudEvent event) {
        if (event.getEventTimestamp() == null) {
            event.setEventTimestamp(Instant.now());
        }

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_AUTH_FRAUD,
                event.getCardNumber(),
                event
        );
        record.headers().add(new RecordHeader("sourceProgram", "COPAUS2C".getBytes()));
        record.headers().add(new RecordHeader("fraudAction",
                event.getAuthFraud().getBytes()));

        return kafkaTemplate.send(record).thenApply(result -> {
            log.info("Fraud event sent: card={}, action={}, txnId={}, acctId={}, partition={}, offset={}",
                    event.getCardNumber(),
                    event.getAuthFraud(),
                    event.getTransactionId(),
                    event.getAccountId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        });
    }
}
