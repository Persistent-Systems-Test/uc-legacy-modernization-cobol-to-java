package com.carddemo.batch.job;

import com.carddemo.batch.model.Customer;
import com.carddemo.batch.model.ExportRecord;
import com.carddemo.batch.processor.CustomerExportProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.FormatterLineAggregator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.ResultSet;

/**
 * Spring Batch job configuration for customer data export.
 * Migrated from: CBEXPORT.cbl (582 lines)
 * JCL source: CBEXPORT.jcl (STEP01: define VSAM cluster, STEP02: run export)
 *
 * Business logic:
 * - Reads all customer records sequentially from CUSTDATA
 * - For each customer, gathers associated records:
 *   - Account data (ACCTDATA)
 *   - Card cross-reference (CARDXREF)
 *   - Transaction history (TRANSACT)
 *   - Card data (CARDDATA)
 * - Writes multi-record export file with record types:
 *   CUST (customer), ACCT (account), XREF (xref), TRAN (transaction), CARD (card)
 * - Generates export statistics (counts per record type)
 *
 * Used for branch migration and data transfer.
 */
@Configuration
public class CustomerExportJobConfig {

    @Value("${batch.output.export-file:data/output/customer-export.dat}")
    private String exportFile;

    @Value("${batch.chunk-size.customer-export:50}")
    private int chunkSize;

    @Bean
    public Job customerExportJob(JobRepository jobRepository,
                                 Step customerExportStep) {
        return new JobBuilder("customerExportJob", jobRepository)
                .start(customerExportStep)
                .build();
    }

    @Bean
    public Step customerExportStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   JdbcCursorItemReader<Customer> customerExportReader,
                                   CustomerExportProcessor customerExportProcessor,
                                   FlatFileItemWriter<ExportRecord> exportFileWriter) {
        return new StepBuilder("customerExportStep", jobRepository)
                .<Customer, ExportRecord>chunk(chunkSize, transactionManager)
                .reader(customerExportReader)
                .processor(customerExportProcessor)
                .writer(exportFileWriter)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<Customer> customerExportReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<Customer>()
                .name("customerExportReader")
                .dataSource(dataSource)
                .sql("SELECT customer_id, first_name, middle_name, last_name, " +
                     "address_line1, address_line2, city, state, zip_code, " +
                     "phone, ssn, credit_score FROM customer ORDER BY customer_id")
                .rowMapper((ResultSet rs, int rowNum) -> {
                    Customer customer = new Customer();
                    customer.setCustomerId(rs.getLong("customer_id"));
                    customer.setFirstName(rs.getString("first_name"));
                    customer.setMiddleName(rs.getString("middle_name"));
                    customer.setLastName(rs.getString("last_name"));
                    customer.setAddressLine1(rs.getString("address_line1"));
                    customer.setAddressLine2(rs.getString("address_line2"));
                    customer.setCity(rs.getString("city"));
                    customer.setState(rs.getString("state"));
                    customer.setZipCode(rs.getString("zip_code"));
                    customer.setPhone(rs.getString("phone"));
                    customer.setSsn(rs.getString("ssn"));
                    customer.setCreditScore(rs.getString("credit_score"));
                    return customer;
                })
                .build();
    }

    @Bean
    public FlatFileItemWriter<ExportRecord> exportFileWriter() {
        FormatterLineAggregator<ExportRecord> lineAggregator = new FormatterLineAggregator<>();
        lineAggregator.setFormat("%-4s%-4s%-9s%-483s");
        BeanWrapperFieldExtractor<ExportRecord> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{"recordType", "sequenceNumber", "customerId", "data"});
        lineAggregator.setFieldExtractor(fieldExtractor);

        return new FlatFileItemWriterBuilder<ExportRecord>()
                .name("exportFileWriter")
                .resource(new PathResource(exportFile))
                .lineAggregator(lineAggregator)
                .build();
    }
}
