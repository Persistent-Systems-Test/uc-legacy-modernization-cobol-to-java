package com.carddemo.batch.job;

import com.carddemo.batch.model.DailyTransaction;
import com.carddemo.batch.processor.TransactionValidationProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch job configuration for daily transaction validation.
 * Migrated from: CBTRN01C.cbl
 * JCL source: POSTTRAN.jcl (originally first step in the pipeline)
 *
 * Business logic:
 * - Reads daily transaction file (DALYTRAN)
 * - Validates each transaction against XREF, ACCOUNT, CARD, CUSTOMER files
 * - Valid transactions pass through; invalid ones are written to reject file
 */
@Configuration
public class TransactionValidationJobConfig {

    @Value("${batch.input.daily-transaction-file:data/input/dailytran.dat}")
    private String dailyTransactionFile;

    @Value("${batch.output.validated-transaction-file:data/output/validated-trans.dat}")
    private String validatedTransactionFile;

    @Value("${batch.output.rejected-transaction-file:data/output/rejected-trans.dat}")
    private String rejectedTransactionFile;

    @Value("${batch.chunk-size.transaction-validation:100}")
    private int chunkSize;

    @Value("${batch.skip-limit.transaction-validation:50}")
    private int skipLimit;

    @Bean
    public Job transactionValidationJob(JobRepository jobRepository,
                                        Step transactionValidationStep) {
        return new JobBuilder("transactionValidationJob", jobRepository)
                .start(transactionValidationStep)
                .build();
    }

    @Bean
    public Step transactionValidationStep(JobRepository jobRepository,
                                          PlatformTransactionManager transactionManager,
                                          FlatFileItemReader<DailyTransaction> dailyTransactionReader,
                                          TransactionValidationProcessor transactionValidationProcessor,
                                          FlatFileItemWriter<DailyTransaction> validatedTransactionWriter) {
        return new StepBuilder("transactionValidationStep", jobRepository)
                .<DailyTransaction, DailyTransaction>chunk(chunkSize, transactionManager)
                .reader(dailyTransactionReader)
                .processor(transactionValidationProcessor)
                .writer(validatedTransactionWriter)
                .faultTolerant()
                .skipLimit(skipLimit)
                .skip(Exception.class)
                .build();
    }

    @Bean
    public FlatFileItemReader<DailyTransaction> dailyTransactionReader() {
        return new FlatFileItemReaderBuilder<DailyTransaction>()
                .name("dailyTransactionReader")
                .resource(new PathResource(dailyTransactionFile))
                .fixedLength()
                .columns(new org.springframework.batch.item.file.transform.Range[]{
                        new org.springframework.batch.item.file.transform.Range(1, 16),
                        new org.springframework.batch.item.file.transform.Range(17, 32),
                        new org.springframework.batch.item.file.transform.Range(33, 34),
                        new org.springframework.batch.item.file.transform.Range(35, 38),
                        new org.springframework.batch.item.file.transform.Range(39, 48),
                        new org.springframework.batch.item.file.transform.Range(49, 98),
                        new org.springframework.batch.item.file.transform.Range(99, 110),
                        new org.springframework.batch.item.file.transform.Range(111, 125),
                        new org.springframework.batch.item.file.transform.Range(126, 175),
                        new org.springframework.batch.item.file.transform.Range(176, 200),
                        new org.springframework.batch.item.file.transform.Range(201, 210)
                })
                .names("transactionId", "cardNumber", "transactionTypeCode",
                        "transactionCategoryCode", "transactionSource",
                        "transactionDescription", "transactionAmount",
                        "merchantId", "merchantName", "merchantCity", "merchantZip")
                .targetType(DailyTransaction.class)
                .build();
    }

    @Bean
    public FlatFileItemWriter<DailyTransaction> validatedTransactionWriter() {
        BeanWrapperFieldExtractor<DailyTransaction> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{
                "transactionId", "cardNumber", "transactionTypeCode",
                "transactionCategoryCode", "transactionSource",
                "transactionDescription", "transactionAmount",
                "merchantId", "merchantName", "merchantCity", "merchantZip"
        });

        DelimitedLineAggregator<DailyTransaction> lineAggregator = new DelimitedLineAggregator<>();
        lineAggregator.setDelimiter(",");
        lineAggregator.setFieldExtractor(fieldExtractor);

        return new FlatFileItemWriterBuilder<DailyTransaction>()
                .name("validatedTransactionWriter")
                .resource(new PathResource(validatedTransactionFile))
                .lineAggregator(lineAggregator)
                .build();
    }
}
