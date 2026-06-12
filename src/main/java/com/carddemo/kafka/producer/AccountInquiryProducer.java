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
import com.carddemo.kafka.model.AccountInquiry;

/**
 * Produces account inquiry responses to {@code carddemo.account.inquiry}.
 * <p>
 * Replaces the MQ MQPUT that COACCT01 used to send account data back on the
 * reply queue. In the legacy system, the reply was correlated using
 * SAVE-CORELID from the original MQ message descriptor.
 */
@Service
public class AccountInquiryProducer {

    private static final Logger log = LoggerFactory.getLogger(AccountInquiryProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AccountInquiryProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> sendRequest(AccountInquiry request) {
        if (request.getTimestamp() == null) {
            request.setTimestamp(Instant.now());
        }
        request.setMessageType(AccountInquiry.MessageType.REQUEST);

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_ACCOUNT_INQUIRY,
                String.valueOf(request.getAccountId()),
                request
        );
        record.headers().add(new RecordHeader("messageType", "REQUEST".getBytes()));
        record.headers().add(new RecordHeader("correlationId",
                request.getCorrelationId().getBytes()));
        record.headers().add(new RecordHeader("sourceProgram", "COACCT01".getBytes()));

        return kafkaTemplate.send(record).thenApply(result -> {
            log.info("Account inquiry request sent: acctId={}, correlationId={}",
                    request.getAccountId(), request.getCorrelationId());
            return result;
        });
    }

    public CompletableFuture<SendResult<String, Object>> sendResponse(AccountInquiry response) {
        if (response.getTimestamp() == null) {
            response.setTimestamp(Instant.now());
        }
        response.setMessageType(AccountInquiry.MessageType.RESPONSE);

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                KafkaTopicConfig.TOPIC_ACCOUNT_INQUIRY,
                String.valueOf(response.getAccountId()),
                response
        );
        record.headers().add(new RecordHeader("messageType", "RESPONSE".getBytes()));
        if (response.getCorrelationId() != null) {
            record.headers().add(new RecordHeader("correlationId",
                    response.getCorrelationId().getBytes()));
        }

        return kafkaTemplate.send(record).thenApply(result -> {
            log.info("Account inquiry response sent: acctId={}, responseCode={}, correlationId={}",
                    response.getAccountId(),
                    response.getResponseCode(),
                    response.getCorrelationId());
            return result;
        });
    }
}
