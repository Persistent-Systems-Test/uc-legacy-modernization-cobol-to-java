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
import com.carddemo.kafka.model.AccountUpdatedEvent;
import com.carddemo.kafka.model.TransactionPostedEvent;

/**
 * Produces transaction-related events to Kafka.
 * <p>
 * Handles two event types:
 * <ul>
 *   <li>{@code carddemo.transaction.posted} — replaces batch transaction
 *       posting from CBTRN01C/CBTRN02C/CBTRN03C and online COTRN00C.</li>
 *   <li>{@code carddemo.account.updated} — replaces VSAM ACCTDAT REWRITE
 *       operations from COACTUPC and IMS PAUTSUM0 segment updates from
 *       COPAUA0C.</li>
 * </ul>
 */
@Service
public class TransactionEventProducer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> sendTransactionPosted(
            TransactionPostedEvent event) {
        if (event.getPostingTimestamp() == null) {
            event.setPostingTimestamp(Instant.now());
        }

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_TRANSACTION_POSTED,
                String.valueOf(event.getAccountId()),
                event
        );
        record.headers().add(new RecordHeader("transactionType",
                event.getTransactionTypeCode().getBytes()));

        return kafkaTemplate.send(record).thenApply(result -> {
            log.info("Transaction posted: txnId={}, acctId={}, type={}, amt={}, partition={}, offset={}",
                    event.getTransactionId(),
                    event.getAccountId(),
                    event.getTransactionTypeCode(),
                    event.getTransactionAmount(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        });
    }

    public CompletableFuture<SendResult<String, Object>> sendAccountUpdated(
            AccountUpdatedEvent event) {
        if (event.getEventTimestamp() == null) {
            event.setEventTimestamp(Instant.now());
        }

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_ACCOUNT_UPDATED,
                String.valueOf(event.getAccountId()),
                event
        );
        record.headers().add(new RecordHeader("changeType",
                event.getChangeType().name().getBytes()));

        return kafkaTemplate.send(record).thenApply(result -> {
            log.info("Account updated: acctId={}, change={}, balance={}, partition={}, offset={}",
                    event.getAccountId(),
                    event.getChangeType(),
                    event.getCurrentBalance(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        });
    }
}
