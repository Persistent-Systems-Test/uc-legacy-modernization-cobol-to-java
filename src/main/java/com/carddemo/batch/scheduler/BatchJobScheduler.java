package com.carddemo.batch.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Scheduled job launcher replicating CA7/Control-M scheduling.
 *
 * CA7 Schedule (CardDemo.ca7):
 * - Daily at 07:00: CLOSEFIL → CBPAUP0J → POSTTRAN → WAITSTEP → OPENFIL
 *   Chain: Close files → Purge auth → Post transactions → Wait → Open files
 *
 * Control-M Schedule (CardDemo.controlm):
 * - DAILY-TransactionBackup: ALL days, time limit 23:00
 *   Chain: CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL
 * - WEEKLY-TransactionTypesDBRefresh: weekly
 *   Job: MNTTRDB2 (maintain transaction types in DB2)
 * - WEEKLY-DisclosureGroupsRefresh: Saturdays (DAYS="SA")
 *   Chain: CLOSEFIL → DISCGRP → INTCALC → OPENFIL
 *
 * Migrated scheduling:
 * - Daily at 02:00 AM: Full daily processing chain
 * - Daily at 03:00 AM: Pending authorization purge
 * - Weekly Saturday at 04:00 AM: Full weekly processing chain
 * - Monthly 1st at 05:00 AM: Statement generation
 */
@Component
public class BatchJobScheduler {

    private static final Logger log = LoggerFactory.getLogger(BatchJobScheduler.class);

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("dailyProcessingChainJob")
    private Job dailyProcessingChainJob;

    @Autowired
    @Qualifier("weeklyProcessingChainJob")
    private Job weeklyProcessingChainJob;

    @Autowired
    @Qualifier("pendingAuthPurgeJob")
    private Job pendingAuthPurgeJob;

    @Autowired
    @Qualifier("transactionReportJob")
    private Job transactionReportJob;

    @Autowired
    @Qualifier("statementGenerationJob")
    private Job statementGenerationJob;

    @Autowired
    @Qualifier("customerExportJob")
    private Job customerExportJob;

    /**
     * Daily processing chain - runs at 2:00 AM every day.
     * Replicates CA7 chain: CLOSEFIL → POSTTRAN → COMBTRAN → backup
     * and Control-M DAILY-TransactionBackup folder.
     */
    @Scheduled(cron = "${batch.schedule.daily-processing:0 0 2 * * *}")
    public void runDailyProcessingChain() {
        try {
            log.info("Starting daily processing chain");
            JobParameters params = new JobParametersBuilder()
                    .addString("processingDate", LocalDate.now().toString())
                    .addString("runTimestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .toJobParameters();
            jobLauncher.run(dailyProcessingChainJob, params);
            log.info("Daily processing chain completed successfully");
        } catch (Exception e) {
            log.error("Daily processing chain failed", e);
        }
    }

    /**
     * Pending authorization purge - runs at 3:00 AM every day.
     * Replicates CA7 CBPAUP0J job (triggered after CLOSEFIL).
     */
    @Scheduled(cron = "${batch.schedule.auth-purge:0 0 3 * * *}")
    public void runPendingAuthPurge() {
        try {
            log.info("Starting pending authorization purge");
            JobParameters params = new JobParametersBuilder()
                    .addString("runTimestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .toJobParameters();
            jobLauncher.run(pendingAuthPurgeJob, params);
            log.info("Pending authorization purge completed");
        } catch (Exception e) {
            log.error("Pending authorization purge failed", e);
        }
    }

    /**
     * Weekly processing chain - runs at 4:00 AM every Saturday.
     * Replicates CA7 weekly chain and Control-M WEEKLY-DisclosureGroupsRefresh (DAYS="SA").
     * Chain: refresh types → refresh disclosure groups → interest calculation
     */
    @Scheduled(cron = "${batch.schedule.weekly-processing:0 0 4 * * SAT}")
    public void runWeeklyProcessingChain() {
        try {
            log.info("Starting weekly processing chain");
            JobParameters params = new JobParametersBuilder()
                    .addString("processingDate", LocalDate.now().toString())
                    .addString("runTimestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .toJobParameters();
            jobLauncher.run(weeklyProcessingChainJob, params);
            log.info("Weekly processing chain completed successfully");
        } catch (Exception e) {
            log.error("Weekly processing chain failed", e);
        }
    }

    /**
     * Transaction report generation - runs at 5:00 AM every day.
     * Replicates TRANREPT.jcl pipeline.
     */
    @Scheduled(cron = "${batch.schedule.transaction-report:0 0 5 * * *}")
    public void runTransactionReport() {
        try {
            log.info("Starting transaction report generation");
            JobParameters params = new JobParametersBuilder()
                    .addString("reportDate", LocalDate.now().toString())
                    .addString("runTimestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .toJobParameters();
            jobLauncher.run(transactionReportJob, params);
            log.info("Transaction report generation completed");
        } catch (Exception e) {
            log.error("Transaction report generation failed", e);
        }
    }

    /**
     * Statement generation - runs at 5:00 AM on the 1st of each month.
     * Replicates CREASTMT.JCL pipeline.
     */
    @Scheduled(cron = "${batch.schedule.statement-generation:0 0 5 1 * *}")
    public void runStatementGeneration() {
        try {
            log.info("Starting statement generation");
            JobParameters params = new JobParametersBuilder()
                    .addString("statementDate", LocalDate.now().toString())
                    .addString("runTimestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .toJobParameters();
            jobLauncher.run(statementGenerationJob, params);
            log.info("Statement generation completed");
        } catch (Exception e) {
            log.error("Statement generation failed", e);
        }
    }
}
