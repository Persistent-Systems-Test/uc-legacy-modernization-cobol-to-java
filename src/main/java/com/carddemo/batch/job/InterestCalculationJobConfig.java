package com.carddemo.batch.job;

import com.carddemo.batch.model.Transaction;
import com.carddemo.batch.model.TransactionCategoryBalance;
import com.carddemo.batch.processor.InterestCalculationProcessor;
import com.carddemo.batch.writer.InterestTransactionWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.ResultSet;

/**
 * Spring Batch job configuration for interest calculation.
 * Migrated from: CBACT04C.cbl (652 lines)
 * JCL source: INTCALC.jcl STEP15, PARM='2022071800'
 *
 * Business logic:
 * - Reads transaction category balance records (TCATBAL) sequentially
 * - For each balance record, looks up disclosure group (DISCGRP) for interest rate
 * - Resolves account via cross-reference (XREF) by alternate key (account ID)
 * - Calculates interest: balance * (annual_rate / 365) * days_in_period
 * - Writes interest transaction to TRANSACT output file
 * - Updates account balance with accrued interest
 *
 * The JCL PARM provides the processing date (YYYYMMDDHH format).
 */
@Configuration
public class InterestCalculationJobConfig {

    @Value("${batch.chunk-size.interest-calculation:50}")
    private int chunkSize;

    @Bean
    public Job interestCalculationJob(JobRepository jobRepository,
                                      Step interestCalculationStep) {
        return new JobBuilder("interestCalculationJob", jobRepository)
                .start(interestCalculationStep)
                .build();
    }

    @Bean
    public Step interestCalculationStep(JobRepository jobRepository,
                                        PlatformTransactionManager transactionManager,
                                        JdbcCursorItemReader<TransactionCategoryBalance> tcatBalanceReader,
                                        InterestCalculationProcessor interestCalculationProcessor,
                                        InterestTransactionWriter interestTransactionWriter) {
        return new StepBuilder("interestCalculationStep", jobRepository)
                .<TransactionCategoryBalance, Transaction>chunk(chunkSize, transactionManager)
                .reader(tcatBalanceReader)
                .processor(interestCalculationProcessor)
                .writer(interestTransactionWriter)
                .faultTolerant()
                .skipLimit(10)
                .skip(Exception.class)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<TransactionCategoryBalance> tcatBalanceReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<TransactionCategoryBalance>()
                .name("tcatBalanceReader")
                .dataSource(dataSource)
                .sql("SELECT account_id, transaction_type_code, transaction_category_code, balance " +
                     "FROM transaction_category_balance ORDER BY account_id, transaction_type_code, transaction_category_code")
                .rowMapper((ResultSet rs, int rowNum) -> {
                    TransactionCategoryBalance tcb = new TransactionCategoryBalance();
                    tcb.setAccountId(rs.getLong("account_id"));
                    tcb.setTransactionTypeCode(rs.getString("transaction_type_code"));
                    tcb.setTransactionCategoryCode(rs.getInt("transaction_category_code"));
                    tcb.setBalance(rs.getBigDecimal("balance"));
                    return tcb;
                })
                .build();
    }
}
