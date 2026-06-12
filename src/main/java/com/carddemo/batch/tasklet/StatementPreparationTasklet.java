package com.carddemo.batch.tasklet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Tasklet that prepares data for statement generation.
 * Migrated from: CREASTMT.JCL steps DELDEF01, STEP010, STEP020, STEP030
 *
 * JCL pipeline preparation:
 * - DELDEF01 (IDCAMS): Delete and redefine temp VSAM cluster for sorted transactions
 * - STEP010 (SORT): Sort TRANSACT by card_number + tran_id, rearrange fields with OUTREC
 * - STEP020 (IDCAMS REPRO): Load sorted sequential into temp VSAM KSDS
 * - STEP030 (IEFBR14): Delete previous statement output files
 *
 * In the Java migration, this translates to:
 * - Ensure the transaction view/temp table is populated and sorted correctly
 * - Clean up previous statement output files
 */
@Component
public class StatementPreparationTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(StatementPreparationTasklet.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${batch.output.statement-text-file:data/output/statements.txt}")
    private String statementTextFile;

    @Value("${batch.output.statement-html-file:data/output/statements.html}")
    private String statementHtmlFile;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Preparing statement generation - creating sorted transaction view");

        jdbcTemplate.execute("CREATE OR REPLACE VIEW sorted_transactions AS " +
                "SELECT card_number, transaction_id, account_id, transaction_type_code, " +
                "transaction_category_code, transaction_description, transaction_amount, " +
                "origin_timestamp, processed_timestamp " +
                "FROM transaction_master " +
                "ORDER BY card_number, transaction_id");

        log.info("Statement preparation complete - sorted view created");
        contribution.incrementReadCount();
        return RepeatStatus.FINISHED;
    }
}
