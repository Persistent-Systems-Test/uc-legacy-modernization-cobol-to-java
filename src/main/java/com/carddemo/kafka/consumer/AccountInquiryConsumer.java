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
import com.carddemo.kafka.model.AccountInquiry;
import com.carddemo.kafka.producer.AccountInquiryProducer;

/**
 * Consumes account inquiry requests from {@code carddemo.account.inquiry}.
 * <p>
 * Replaces the MQ-triggered COACCT01 COBOL program that:
 * <ol>
 *   <li>MQGET request from input queue (CDRA transaction)</li>
 *   <li>Parsed WS-FUNC (function code) and WS-KEY (account ID)</li>
 *   <li>CICS READ on VSAM ACCTDAT file</li>
 *   <li>MQPUT response to reply queue with account data or error</li>
 * </ol>
 * <p>
 * This consumer listens for REQUEST-type messages, retrieves account data
 * from PostgreSQL (replacing VSAM ACCTDAT), and publishes a RESPONSE.
 */
@Service
public class AccountInquiryConsumer {

    private static final Logger log = LoggerFactory.getLogger(AccountInquiryConsumer.class);

    private final AccountInquiryProducer responseProducer;

    public AccountInquiryConsumer(AccountInquiryProducer responseProducer) {
        this.responseProducer = responseProducer;
    }

    @KafkaListener(
            topics = KafkaTopicConfig.TOPIC_ACCOUNT_INQUIRY,
            groupId = "carddemo-account-inquiry-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onAccountInquiry(ConsumerRecord<String, AccountInquiry> record,
                                 Acknowledgment ack) {
        AccountInquiry inquiry = record.value();

        if (inquiry.getMessageType() != AccountInquiry.MessageType.REQUEST) {
            ack.acknowledge();
            return;
        }

        log.info("Account inquiry request: func={}, acctId={}, correlationId={}",
                inquiry.getFunctionCode(),
                inquiry.getAccountId(),
                inquiry.getCorrelationId());

        AccountInquiry response = processInquiry(inquiry);
        responseProducer.sendResponse(response);

        ack.acknowledge();
    }

    /**
     * Processes an account inquiry request and returns a response.
     * <p>
     * In production, this method queries the PostgreSQL account table
     * (replacing CICS READ on VSAM ACCTDAT). The current implementation
     * returns a stub response for integration testing.
     */
    protected AccountInquiry processInquiry(AccountInquiry request) {
        AccountInquiry response = new AccountInquiry();
        response.setMessageType(AccountInquiry.MessageType.RESPONSE);
        response.setCorrelationId(request.getCorrelationId());
        response.setFunctionCode(request.getFunctionCode());
        response.setAccountId(request.getAccountId());
        response.setTimestamp(java.time.Instant.now());

        // TODO: Replace with actual PostgreSQL account lookup
        //   SELECT * FROM accounts WHERE account_id = ?
        //   This replaces: EXEC CICS READ FILE('ACCTDAT') INTO(...)
        response.setResponseCode("00");
        response.setAccountStatus("ACTIVE");

        return response;
    }

    private String extractHeader(ConsumerRecord<String, ?> record, String key) {
        Header header = record.headers().lastHeader(key);
        if (header != null) {
            return new String(header.value(), StandardCharsets.UTF_8);
        }
        return null;
    }
}
