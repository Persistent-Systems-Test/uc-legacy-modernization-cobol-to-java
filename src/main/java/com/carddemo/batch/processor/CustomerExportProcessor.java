package com.carddemo.batch.processor;

import com.carddemo.batch.model.Customer;
import com.carddemo.batch.model.ExportRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Processor that creates export records from customer data.
 * Migrated from: CBEXPORT.cbl (paragraphs 2000-PROCESS-CUSTOMER through 2500-*)
 *
 * Processing steps:
 * 1. Create CUST record type with customer demographic data
 * 2. Assign sequential export number
 *
 * Note: In the full export, associated ACCT, XREF, TRAN, CARD records are
 * gathered and written separately. This processor handles the customer record;
 * the writer handles gathering related records via database queries.
 */
@Component
public class CustomerExportProcessor implements ItemProcessor<Customer, ExportRecord> {

    private static final Logger log = LoggerFactory.getLogger(CustomerExportProcessor.class);
    private final AtomicInteger sequenceCounter = new AtomicInteger(0);

    @Override
    public ExportRecord process(Customer customer) throws Exception {
        ExportRecord record = new ExportRecord();
        record.setRecordType("CUST");
        record.setSequenceNumber(sequenceCounter.incrementAndGet());
        record.setCustomerId(String.valueOf(customer.getCustomerId()));

        String data = String.format("%-25s%-25s%-25s%-50s%-50s%-25s%-2s%-10s%-15s",
                nullSafe(customer.getFirstName()),
                nullSafe(customer.getMiddleName()),
                nullSafe(customer.getLastName()),
                nullSafe(customer.getAddressLine1()),
                nullSafe(customer.getAddressLine2()),
                nullSafe(customer.getCity()),
                nullSafe(customer.getState()),
                nullSafe(customer.getZipCode()),
                nullSafe(customer.getPhone()));
        record.setData(data);

        log.debug("Exported customer {} (seq={})", customer.getCustomerId(), record.getSequenceNumber());
        return record;
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
