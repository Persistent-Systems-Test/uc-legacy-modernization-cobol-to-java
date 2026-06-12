package com.carddemo.kafka.consumer;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import com.carddemo.kafka.config.KafkaTopicConfig;
import com.carddemo.kafka.model.AuthorizationReply;

/**
 * Consumes authorization reply events from {@code carddemo.auth.reply}.
 * <p>
 * Replaces the MQ MQGET call that the requesting system used to retrieve
 * authorization responses from the legacy MQ reply queue. In the legacy flow,
 * COPAUA0C would MQPUT the response with the original correlation ID from the
 * request message descriptor (MQMD-CORRELID), allowing the requestor to
 * retrieve it via MQGET with matching options.
 * <p>
 * In the modernized flow, the correlation ID is carried in a Kafka header,
 * enabling consumers to match replies to their original requests.
 */
@Service
public class AuthorizationReplyConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuthorizationReplyConsumer.class);

    /**
     * Processes an authorization reply.
     * <p>
     * Subclasses or downstream services should override or listen to the
     * application event to handle the reply (e.g., update a pending request
     * tracker, notify the original requestor via WebSocket/SSE, etc.).
     */
    @KafkaListener(
            topics = KafkaTopicConfig.TOPIC_AUTH_REPLY,
            groupId = "carddemo-auth-reply-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onAuthorizationReply(ConsumerRecord<String, AuthorizationReply> record,
                                     Acknowledgment ack) {
        AuthorizationReply reply = record.value();
        String correlationId = extractHeader(record, "correlationId");

        log.info("Auth reply received: card={}, txnId={}, responseCode={}, correlationId={}, " +
                        "approvedAmt={}, partition={}, offset={}",
                reply.getCardNumber(),
                reply.getTransactionId(),
                reply.getAuthResponseCode(),
                correlationId,
                reply.getApprovedAmount(),
                record.partition(),
                record.offset());

        processReply(reply, correlationId);

        ack.acknowledge();
    }

    /**
     * Extension point for reply processing.
     * Default implementation logs the reply; override for custom behavior.
     */
    protected void processReply(AuthorizationReply reply, String correlationId) {
        boolean approved = "00".equals(reply.getAuthResponseCode());
        log.info("Authorization {}: card={}, reason={}",
                approved ? "APPROVED" : "DECLINED",
                reply.getCardNumber(),
                reply.getAuthResponseReason());
    }

    private String extractHeader(ConsumerRecord<String, ?> record, String key) {
        Header header = record.headers().lastHeader(key);
        if (header != null) {
            return new String(header.value(), StandardCharsets.UTF_8);
        }
        return null;
    }
}
