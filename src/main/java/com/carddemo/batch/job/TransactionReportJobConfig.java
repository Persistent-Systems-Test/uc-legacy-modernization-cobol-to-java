package com.carddemo.batch.job;

import com.carddemo.batch.model.Transaction;
import com.carddemo.batch.processor.TransactionReportProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.FormatterLineAggregator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch job configuration for transaction reporting.
 * Migrated from: CBTRN03C.cbl (649 lines)
 * JCL source: TRANREPT.jcl STEP10R
 *
 * Business logic:
 * - Reads sorted/filtered transaction file (produced by SORT step in JCL)
 * - Enriches with cross-reference data (CARDXREF) for account info
 * - Looks up transaction type description (TRANTYPE)
 * - Looks up transaction category description (TRANCATG)
 * - Generates formatted report with date range filter from DATEPARM
 * - Report includes: page headers, transaction details, subtotals by card, grand total
 *
 * The JCL pipeline first UNLOADs VSAM → sequential, SORTs by card + date,
 * then feeds sorted file to CBTRN03C.
 */
@Configuration
public class TransactionReportJobConfig {

    @Value("${batch.input.transaction-file:data/input/transactions.dat}")
    private String transactionFile;

    @Value("${batch.output.report-file:data/output/transaction-report.txt}")
    private String reportFile;

    @Value("${batch.chunk-size.transaction-report:200}")
    private int chunkSize;

    @Bean
    public Job transactionReportJob(JobRepository jobRepository,
                                    Step transactionReportStep) {
        return new JobBuilder("transactionReportJob", jobRepository)
                .start(transactionReportStep)
                .build();
    }

    @Bean
    public Step transactionReportStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager,
                                      FlatFileItemReader<Transaction> transactionReportReader,
                                      TransactionReportProcessor transactionReportProcessor,
                                      FlatFileItemWriter<String> reportWriter) {
        return new StepBuilder("transactionReportStep", jobRepository)
                .<Transaction, String>chunk(chunkSize, transactionManager)
                .reader(transactionReportReader)
                .processor(transactionReportProcessor)
                .writer(reportWriter)
                .build();
    }

    @Bean
    public FlatFileItemReader<Transaction> transactionReportReader() {
        return new FlatFileItemReaderBuilder<Transaction>()
                .name("transactionReportReader")
                .resource(new PathResource(transactionFile))
                .fixedLength()
                .columns(new org.springframework.batch.item.file.transform.Range[]{
                        new org.springframework.batch.item.file.transform.Range(1, 16),
                        new org.springframework.batch.item.file.transform.Range(17, 27),
                        new org.springframework.batch.item.file.transform.Range(28, 29),
                        new org.springframework.batch.item.file.transform.Range(30, 33),
                        new org.springframework.batch.item.file.transform.Range(34, 43),
                        new org.springframework.batch.item.file.transform.Range(44, 93),
                        new org.springframework.batch.item.file.transform.Range(94, 105),
                        new org.springframework.batch.item.file.transform.Range(106, 120),
                        new org.springframework.batch.item.file.transform.Range(121, 170),
                        new org.springframework.batch.item.file.transform.Range(171, 195),
                        new org.springframework.batch.item.file.transform.Range(196, 205),
                        new org.springframework.batch.item.file.transform.Range(206, 221),
                        new org.springframework.batch.item.file.transform.Range(222, 247),
                        new org.springframework.batch.item.file.transform.Range(248, 273)
                })
                .names("transactionId", "accountId", "transactionTypeCode",
                        "transactionCategoryCode", "transactionSource",
                        "transactionDescription", "transactionAmount",
                        "merchantId", "merchantName", "merchantCity", "merchantZip",
                        "cardNumber", "originTimestamp", "processedTimestamp")
                .targetType(Transaction.class)
                .build();
    }

    @Bean
    public FlatFileItemWriter<String> reportWriter() {
        return new FlatFileItemWriterBuilder<String>()
                .name("reportWriter")
                .resource(new PathResource(reportFile))
                .lineAggregator(item -> item)
                .build();
    }
}
