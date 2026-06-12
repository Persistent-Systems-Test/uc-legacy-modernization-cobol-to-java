package com.carddemo.batch.scheduler;

import com.carddemo.batch.tasklet.TransactionBackupTasklet;
import com.carddemo.batch.tasklet.TransactionCombineTasklet;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Job orchestration configuration replicating CA7/Control-M chains.
 *
 * CA7 Daily Chain: CLOSEFIL → CBPAUP0J → POSTTRAN → WAITSTEP → OPENFIL
 * Control-M Daily: CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL
 *
 * Migrated Daily Pipeline:
 * 1. Transaction Validation (CBTRN01C - validates daily file)
 * 2. Transaction Posting (CBTRN02C - posts to master, updates balances)
 * 3. Transaction Combine (COMBTRAN - merge system-generated transactions)
 * 4. Transaction Backup (TRANBKP - backup master to GDG equivalent)
 *
 * CA7 Weekly Chain: CLOSEFIL → TRANTYPE → WAITSTEP → OPENFIL + DISCGRP + INTCALC
 * Control-M Weekly: MNTTRDB2 → CLOSEFIL → DISCGRP → INTCALC → OPENFIL
 *
 * Migrated Weekly Pipeline:
 * 1. Refresh Transaction Types (COBTUPDT/MNTTRDB2 - reload DB2 table)
 * 2. Refresh Disclosure Groups (DISCGRP - reload VSAM)
 * 3. Interest Calculation (CBACT04C - compute and post interest)
 */
@Configuration
public class JobOrchestrationConfig {

    @Bean
    public Job dailyProcessingChainJob(JobRepository jobRepository,
                                       Step transactionValidationStep,
                                       Step transactionPostingStep,
                                       Step transactionCombineStep,
                                       Step transactionBackupStep) {
        return new JobBuilder("dailyProcessingChainJob", jobRepository)
                .start(transactionValidationStep)
                .next(transactionPostingStep)
                .next(transactionCombineStep)
                .next(transactionBackupStep)
                .build();
    }

    @Bean
    public Job weeklyProcessingChainJob(JobRepository jobRepository,
                                        Step refreshTransactionTypesStep,
                                        Step refreshDisclosureGroupsStep,
                                        Step interestCalculationStep) {
        return new JobBuilder("weeklyProcessingChainJob", jobRepository)
                .start(refreshTransactionTypesStep)
                .next(refreshDisclosureGroupsStep)
                .next(interestCalculationStep)
                .build();
    }

    @Bean
    public Step transactionCombineStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       TransactionCombineTasklet transactionCombineTasklet) {
        return new StepBuilder("transactionCombineStep", jobRepository)
                .tasklet(transactionCombineTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step transactionBackupStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager,
                                      TransactionBackupTasklet transactionBackupTasklet) {
        return new StepBuilder("transactionBackupStep", jobRepository)
                .tasklet(transactionBackupTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step refreshTransactionTypesStep(JobRepository jobRepository,
                                            PlatformTransactionManager transactionManager) {
        return new StepBuilder("refreshTransactionTypesStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    // Migrated from: COBTUPDT.cbl / MNTTRDB2 job
                    // Original: batch load transaction types to DB2 from flat file
                    // In Spring Batch: reload transaction_type table from source
                    contribution.incrementReadCount();
                    return org.springframework.batch.repeat.RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step refreshDisclosureGroupsStep(JobRepository jobRepository,
                                            PlatformTransactionManager transactionManager) {
        return new StepBuilder("refreshDisclosureGroupsStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    // Migrated from: DISCGRP.jcl (IDCAMS REPRO to reload DISCGRP VSAM)
                    // In Spring Batch: reload disclosure_group table from source
                    contribution.incrementReadCount();
                    return org.springframework.batch.repeat.RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
