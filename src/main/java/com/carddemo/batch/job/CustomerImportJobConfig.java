package com.carddemo.batch.job;

import com.carddemo.batch.model.ExportRecord;
import com.carddemo.batch.processor.CustomerImportProcessor;
import com.carddemo.batch.writer.CustomerImportWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.transform.Range;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch job configuration for customer data import.
 * Migrated from: CBIMPORT.cbl (487 lines)
 * JCL source: CBIMPORT.jcl
 *
 * Business logic:
 * - Reads multi-record export file (produced by CBEXPORT)
 * - Splits records by type into separate normalized target files:
 *   - CUSTOUT (customer records)
 *   - ACCTOUT (account records)
 *   - XREFOUT (cross-reference records)
 *   - TRNXOUT (transaction records)
 *   - CARDOUT (card records)
 * - Validates data integrity using checksums
 * - Writes error records to ERROUT
 * - Generates import statistics and error reports
 */
@Configuration
public class CustomerImportJobConfig {

    @Value("${batch.input.import-file:data/input/customer-export.dat}")
    private String importFile;

    @Value("${batch.chunk-size.customer-import:100}")
    private int chunkSize;

    @Value("${batch.skip-limit.customer-import:50}")
    private int skipLimit;

    @Bean
    public Job customerImportJob(JobRepository jobRepository,
                                 Step customerImportStep) {
        return new JobBuilder("customerImportJob", jobRepository)
                .start(customerImportStep)
                .build();
    }

    @Bean
    public Step customerImportStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   FlatFileItemReader<ExportRecord> importFileReader,
                                   CustomerImportProcessor customerImportProcessor,
                                   CustomerImportWriter customerImportWriter) {
        return new StepBuilder("customerImportStep", jobRepository)
                .<ExportRecord, ExportRecord>chunk(chunkSize, transactionManager)
                .reader(importFileReader)
                .processor(customerImportProcessor)
                .writer(customerImportWriter)
                .faultTolerant()
                .skipLimit(skipLimit)
                .skip(Exception.class)
                .build();
    }

    @Bean
    public FlatFileItemReader<ExportRecord> importFileReader() {
        return new FlatFileItemReaderBuilder<ExportRecord>()
                .name("importFileReader")
                .resource(new PathResource(importFile))
                .fixedLength()
                .columns(new Range[]{
                        new Range(1, 4),
                        new Range(5, 8),
                        new Range(9, 17),
                        new Range(18, 500)
                })
                .names("recordType", "sequenceNumber", "customerId", "data")
                .targetType(ExportRecord.class)
                .build();
    }
}
