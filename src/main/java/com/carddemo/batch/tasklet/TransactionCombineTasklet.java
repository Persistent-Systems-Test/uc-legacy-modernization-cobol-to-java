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
 * Tasklet that combines and sorts transaction files.
 * Migrated from: COMBTRAN.jcl
 *
 * JCL pipeline:
 * - STEP05R (SORT): Sort and merge current transaction backup + system-generated
 *   transactions by TRAN-ID ascending. Input is concatenation of:
 *   - AWS.M2.CARDDEMO.TRANSACT.BKUP(0) (current backup)
 *   - AWS.M2.CARDDEMO.SYSTRAN(0) (system-generated, e.g., interest charges)
 *   Output: AWS.M2.CARDDEMO.TRANSACT.COMBINED(+1)
 *
 * - STEP10 (IDCAMS REPRO): Load combined sequential file back into
 *   TRANSACT VSAM KSDS master. REPRO INFILE(TRANSACT) OUTFILE(TRANVSAM)
 *
 * In Java, this is a simple merge + reload into the transaction master table,
 * equivalent to the SORT + REPRO pipeline.
 */
@Component
public class TransactionCombineTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(TransactionCombineTasklet.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Combining transactions - merging system-generated into master");

        int merged = jdbcTemplate.update(
                "INSERT INTO transaction_master " +
                "(transaction_id, account_id, transaction_type_code, transaction_category_code, " +
                "transaction_source, transaction_description, transaction_amount, " +
                "card_number, origin_timestamp, processed_timestamp) " +
                "SELECT transaction_id, account_id, transaction_type_code, transaction_category_code, " +
                "transaction_source, transaction_description, transaction_amount, " +
                "card_number, origin_timestamp, processed_timestamp " +
                "FROM system_generated_transactions " +
                "WHERE transaction_id NOT IN (SELECT transaction_id FROM transaction_master)");

        log.info("Combined {} system-generated transactions into master", merged);
        contribution.incrementWriteCount(merged);
        return RepeatStatus.FINISHED;
    }
}
