package com.carddemo.batch.job;

import com.carddemo.batch.model.DailyTransaction;
import com.carddemo.batch.model.Transaction;
import com.carddemo.batch.processor.TransactionPostingProcessor;
import com.carddemo.batch.writer.TransactionPostingWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch job configuration for daily transaction posting.
 * Migrated from: CBTRN02C.cbl (731 lines)
 * JCL source: POSTTRAN.jcl STEP15
 *
 * Business logic:
 * - Reads validated daily transactions (DALYTRAN)
 * - Validates card number against cross-reference file (XREF)
 * - Resolves account ID from XREF
 * - Updates transaction category balance (TCATBAL) — creates record if not found
 * - Updates account balance (ACCTDATA)
 * - Writes posted transaction to TRANSACT master file
 * - Rejects invalid transactions to DALYREJS with failure reason
 */
@Configuration
public class DailyTransactionPostingJobConfig {

    @Value("${batch.input.validated-transaction-file:data/output/validated-trans.dat}")
    private String validatedTransactionFile;

    @Value("${batch.output.rejected-file:data/output/daily-rejects.dat}")
    private String rejectedFile;

    @Value("${batch.chunk-size.transaction-posting:100}")
    private int chunkSize;

    @Value("${batch.skip-limit.transaction-posting:25}")
    private int skipLimit;

    @Bean
    public Job dailyTransactionPostingJob(JobRepository jobRepository,
                                          Step transactionPostingStep) {
        return new JobBuilder("dailyTransactionPostingJob", jobRepository)
                .start(transactionPostingStep)
                .build();
    }

    @Bean
    public Step transactionPostingStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       FlatFileItemReader<DailyTransaction> postingInputReader,
                                       TransactionPostingProcessor transactionPostingProcessor,
                                       TransactionPostingWriter transactionPostingWriter) {
        return new StepBuilder("transactionPostingStep", jobRepository)
                .<DailyTransaction, Transaction>chunk(chunkSize, transactionManager)
                .reader(postingInputReader)
                .processor(transactionPostingProcessor)
                .writer(transactionPostingWriter)
                .faultTolerant()
                .skipLimit(skipLimit)
                .skip(Exception.class)
                .build();
    }

    @Bean
    public FlatFileItemReader<DailyTransaction> postingInputReader() {
        return new FlatFileItemReaderBuilder<DailyTransaction>()
                .name("postingInputReader")
                .resource(new PathResource(validatedTransactionFile))
                .delimited()
                .names("transactionId", "cardNumber", "transactionTypeCode",
                        "transactionCategoryCode", "transactionSource",
                        "transactionDescription", "transactionAmount",
                        "merchantId", "merchantName", "merchantCity", "merchantZip")
                .targetType(DailyTransaction.class)
                .build();
    }
}
