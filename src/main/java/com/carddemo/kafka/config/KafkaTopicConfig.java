package com.carddemo.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka topic auto-creation configuration.
 * <p>
 * Mirrors the topic definitions in {@code kafka/topics.yml} so that topics are
 * created programmatically when the application starts against a new cluster.
 * In production the topics should be pre-created via the YAML config or
 * Terraform/Ansible; this class serves as a safety net.
 */
@Configuration
public class KafkaTopicConfig {

    @Value("${topics.carddemo.auth.request.partitions:12}")
    private int authRequestPartitions;

    @Value("${topics.carddemo.auth.request.replication-factor:3}")
    private int authRequestReplication;

    @Value("${topics.carddemo.auth.reply.partitions:12}")
    private int authReplyPartitions;

    @Value("${topics.carddemo.auth.reply.replication-factor:3}")
    private int authReplyReplication;

    @Value("${topics.carddemo.auth.fraud.partitions:6}")
    private int fraudPartitions;

    @Value("${topics.carddemo.auth.fraud.replication-factor:3}")
    private int fraudReplication;

    @Value("${topics.carddemo.account.inquiry.partitions:6}")
    private int accountInquiryPartitions;

    @Value("${topics.carddemo.account.inquiry.replication-factor:3}")
    private int accountInquiryReplication;

    @Value("${topics.carddemo.system.date.partitions:3}")
    private int systemDatePartitions;

    @Value("${topics.carddemo.system.date.replication-factor:3}")
    private int systemDateReplication;

    @Value("${topics.carddemo.transaction.posted.partitions:12}")
    private int txnPostedPartitions;

    @Value("${topics.carddemo.transaction.posted.replication-factor:3}")
    private int txnPostedReplication;

    @Value("${topics.carddemo.account.updated.partitions:6}")
    private int accountUpdatedPartitions;

    @Value("${topics.carddemo.account.updated.replication-factor:3}")
    private int accountUpdatedReplication;

    public static final String TOPIC_AUTH_REQUEST = "carddemo.auth.request";
    public static final String TOPIC_AUTH_REPLY = "carddemo.auth.reply";
    public static final String TOPIC_AUTH_FRAUD = "carddemo.auth.fraud";
    public static final String TOPIC_ACCOUNT_INQUIRY = "carddemo.account.inquiry";
    public static final String TOPIC_SYSTEM_DATE = "carddemo.system.date";
    public static final String TOPIC_TRANSACTION_POSTED = "carddemo.transaction.posted";
    public static final String TOPIC_ACCOUNT_UPDATED = "carddemo.account.updated";

    @Bean
    public NewTopic authRequestTopic() {
        return TopicBuilder.name(TOPIC_AUTH_REQUEST)
                .partitions(authRequestPartitions)
                .replicas(authRequestReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .build();
    }

    @Bean
    public NewTopic authReplyTopic() {
        return TopicBuilder.name(TOPIC_AUTH_REPLY)
                .partitions(authReplyPartitions)
                .replicas(authReplyReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "259200000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .build();
    }

    @Bean
    public NewTopic authFraudTopic() {
        return TopicBuilder.name(TOPIC_AUTH_FRAUD)
                .partitions(fraudPartitions)
                .replicas(fraudReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "7776000000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .build();
    }

    @Bean
    public NewTopic accountInquiryTopic() {
        return TopicBuilder.name(TOPIC_ACCOUNT_INQUIRY)
                .partitions(accountInquiryPartitions)
                .replicas(accountInquiryReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .build();
    }

    @Bean
    public NewTopic systemDateTopic() {
        return TopicBuilder.name(TOPIC_SYSTEM_DATE)
                .partitions(systemDatePartitions)
                .replicas(systemDateReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "snappy")
                .build();
    }

    @Bean
    public NewTopic transactionPostedTopic() {
        return TopicBuilder.name(TOPIC_TRANSACTION_POSTED)
                .partitions(txnPostedPartitions)
                .replicas(txnPostedReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .build();
    }

    @Bean
    public NewTopic accountUpdatedTopic() {
        return TopicBuilder.name(TOPIC_ACCOUNT_UPDATED)
                .partitions(accountUpdatedPartitions)
                .replicas(accountUpdatedReplication)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_COMPACT)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "lz4")
                .config(TopicConfig.MIN_COMPACTION_LAG_MS_CONFIG, "3600000")
                .build();
    }
}
