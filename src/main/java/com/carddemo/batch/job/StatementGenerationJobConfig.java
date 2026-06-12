package com.carddemo.batch.job;

import com.carddemo.batch.model.CardXref;
import com.carddemo.batch.processor.StatementGenerationProcessor;
import com.carddemo.batch.tasklet.StatementPreparationTasklet;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.ResultSet;

/**
 * Spring Batch job configuration for statement generation.
 * Migrated from: CBSTM03A.CBL / CBSTM03B.CBL (924+ lines combined)
 * JCL source: CREASTMT.JCL (4 steps)
 *
 * JCL pipeline:
 * - STEP010 (SORT): Copy TRANSACT VSAM → sequential, sorted by card+tranId,
 *   rearranging fields (OUTREC) so card number becomes the leading key
 * - STEP020 (IDCAMS REPRO): Load sorted sequential file into temp VSAM KSDS
 * - STEP030 (IEFBR14): Delete previous statement output files
 * - STEP040 (CBSTM03A): Generate statements in plain text + HTML
 *
 * Business logic (CBSTM03A):
 * - Reads XREF file sequentially to iterate through all cards
 * - For each card, reads associated transactions from sorted TRNXFILE
 * - Looks up account (ACCTDATA) and customer (CUSTDATA) info
 * - Generates statement header (customer/account info)
 * - Lists all transactions with running balance
 * - Produces both plain text (STMTFILE) and HTML (HTMLFILE) output
 * - Uses COMP/COMP-3 variables for calculations
 * - Calls subroutine CBSTM03B for file I/O operations
 */
@Configuration
public class StatementGenerationJobConfig {

    @Value("${batch.output.statement-text-file:data/output/statements.txt}")
    private String statementTextFile;

    @Value("${batch.output.statement-html-file:data/output/statements.html}")
    private String statementHtmlFile;

    @Value("${batch.chunk-size.statement-generation:25}")
    private int chunkSize;

    @Bean
    public Job statementGenerationJob(JobRepository jobRepository,
                                      Step statementPreparationStep,
                                      Step statementGenerationStep) {
        return new JobBuilder("statementGenerationJob", jobRepository)
                .start(statementPreparationStep)
                .next(statementGenerationStep)
                .build();
    }

    @Bean
    public Step statementPreparationStep(JobRepository jobRepository,
                                         PlatformTransactionManager transactionManager,
                                         StatementPreparationTasklet statementPreparationTasklet) {
        return new StepBuilder("statementPreparationStep", jobRepository)
                .tasklet(statementPreparationTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step statementGenerationStep(JobRepository jobRepository,
                                        PlatformTransactionManager transactionManager,
                                        JdbcCursorItemReader<CardXref> cardXrefReader,
                                        StatementGenerationProcessor statementGenerationProcessor,
                                        FlatFileItemWriter<String> statementWriter) {
        return new StepBuilder("statementGenerationStep", jobRepository)
                .<CardXref, String>chunk(chunkSize, transactionManager)
                .reader(cardXrefReader)
                .processor(statementGenerationProcessor)
                .writer(statementWriter)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<CardXref> cardXrefReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<CardXref>()
                .name("cardXrefReader")
                .dataSource(dataSource)
                .sql("SELECT card_number, customer_id, account_id FROM card_xref ORDER BY card_number")
                .rowMapper((ResultSet rs, int rowNum) -> {
                    CardXref xref = new CardXref();
                    xref.setCardNumber(rs.getString("card_number"));
                    xref.setCustomerId(rs.getLong("customer_id"));
                    xref.setAccountId(rs.getLong("account_id"));
                    return xref;
                })
                .build();
    }

    @Bean
    public FlatFileItemWriter<String> statementWriter() {
        return new FlatFileItemWriterBuilder<String>()
                .name("statementWriter")
                .resource(new PathResource(statementTextFile))
                .lineAggregator(item -> item)
                .build();
    }
}
