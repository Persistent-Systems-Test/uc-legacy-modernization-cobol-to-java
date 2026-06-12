package com.carddemo.batch.tasklet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Tasklet that creates a backup of the transaction master.
 * Migrated from: TRANBKP.jcl (referenced in Control-M DAILY-TransactionBackup)
 *
 * In the mainframe world, this was an IDCAMS REPRO from VSAM KSDS to sequential GDG.
 * In the Java migration, this creates a backup snapshot in a backup table.
 */
@Component
public class TransactionBackupTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(TransactionBackupTasklet.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Creating transaction master backup");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS transaction_master_backup AS " +
                "SELECT * FROM transaction_master WHERE 1=0");

        int backed = jdbcTemplate.update(
                "INSERT INTO transaction_master_backup " +
                "SELECT * FROM transaction_master");

        log.info("Backed up {} transactions", backed);
        contribution.incrementWriteCount(backed);
        return RepeatStatus.FINISHED;
    }
}
