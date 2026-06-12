package com.carddemo.batch.job;

import com.carddemo.batch.model.PendingAuthorization;
import com.carddemo.batch.processor.PendingAuthPurgeProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.ResultSet;

/**
 * Spring Batch job configuration for purging expired pending authorizations.
 * Migrated from: CBPAUP0C.cbl (IMS DLI batch program)
 * Scheduler: CA7 chain — CLOSEFIL triggers CBPAUP0J
 *
 * Business logic:
 * - Scans all pending authorization records (originally IMS DLI segments)
 * - Checks expiration timestamp against current system time
 * - Deletes (purges) expired authorization records
 * - Maintains purge statistics (count of purged records)
 *
 * Original IMS DLI calls: GU, GN, DLET on PENDING-AUTH segment.
 * Migrated to JDBC-based processing against relational table.
 */
@Configuration
public class PendingAuthPurgeJobConfig {

    @Value("${batch.chunk-size.auth-purge:100}")
    private int chunkSize;

    @Bean
    public Job pendingAuthPurgeJob(JobRepository jobRepository,
                                   Step pendingAuthPurgeStep) {
        return new JobBuilder("pendingAuthPurgeJob", jobRepository)
                .start(pendingAuthPurgeStep)
                .build();
    }

    @Bean
    public Step pendingAuthPurgeStep(JobRepository jobRepository,
                                     PlatformTransactionManager transactionManager,
                                     JdbcCursorItemReader<PendingAuthorization> expiredAuthReader,
                                     PendingAuthPurgeProcessor pendingAuthPurgeProcessor,
                                     JdbcBatchItemWriter<PendingAuthorization> authPurgeWriter) {
        return new StepBuilder("pendingAuthPurgeStep", jobRepository)
                .<PendingAuthorization, PendingAuthorization>chunk(chunkSize, transactionManager)
                .reader(expiredAuthReader)
                .processor(pendingAuthPurgeProcessor)
                .writer(authPurgeWriter)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<PendingAuthorization> expiredAuthReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<PendingAuthorization>()
                .name("expiredAuthReader")
                .dataSource(dataSource)
                .sql("SELECT authorization_id, card_number, account_id, amount, " +
                     "authorization_timestamp, expiration_timestamp, merchant_id, status " +
                     "FROM pending_authorization " +
                     "WHERE expiration_timestamp < CURRENT_TIMESTAMP AND status = 'PENDING'")
                .rowMapper((ResultSet rs, int rowNum) -> {
                    PendingAuthorization auth = new PendingAuthorization();
                    auth.setAuthorizationId(rs.getString("authorization_id"));
                    auth.setCardNumber(rs.getString("card_number"));
                    auth.setAccountId(rs.getLong("account_id"));
                    auth.setAmount(rs.getBigDecimal("amount"));
                    auth.setAuthorizationTimestamp(rs.getTimestamp("authorization_timestamp").toLocalDateTime());
                    auth.setExpirationTimestamp(rs.getTimestamp("expiration_timestamp").toLocalDateTime());
                    auth.setMerchantId(rs.getString("merchant_id"));
                    auth.setStatus(rs.getString("status"));
                    return auth;
                })
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<PendingAuthorization> authPurgeWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<PendingAuthorization>()
                .dataSource(dataSource)
                .sql("DELETE FROM pending_authorization WHERE authorization_id = :authorizationId")
                .beanMapped()
                .build();
    }
}
