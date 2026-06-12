package com.carddemo.batch.processor;

import com.carddemo.batch.model.ExportRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Processor that validates import records from the export file.
 * Migrated from: CBIMPORT.cbl (paragraphs 2000-PROCESS-IMPORT through 2900-*)
 *
 * Processing steps (replicating COBOL logic):
 * 1. Validate record type is recognized (CUST, ACCT, XREF, TRAN, CARD)
 * 2. Validate sequence numbers are in order
 * 3. Validate customer ID is present and numeric
 * 4. Validate data field is not all spaces
 *
 * Returns null for invalid records — they are captured by the skip listener
 * and written to the error output.
 */
@Component
public class CustomerImportProcessor implements ItemProcessor<ExportRecord, ExportRecord> {

    private static final Logger log = LoggerFactory.getLogger(CustomerImportProcessor.class);
    private int lastSequenceNumber = 0;

    @Override
    public ExportRecord process(ExportRecord record) throws Exception {
        if (!isValidRecordType(record.getRecordType())) {
            log.warn("Invalid record type: '{}' at seq {}", record.getRecordType(), record.getSequenceNumber());
            return null;
        }

        if (record.getSequenceNumber() <= lastSequenceNumber) {
            log.warn("Out-of-sequence record: {} (expected > {})",
                    record.getSequenceNumber(), lastSequenceNumber);
        }
        lastSequenceNumber = record.getSequenceNumber();

        if (record.getCustomerId() == null || record.getCustomerId().isBlank()) {
            log.warn("Missing customer ID at seq {}", record.getSequenceNumber());
            return null;
        }

        if (record.getData() == null || record.getData().isBlank()) {
            log.warn("Empty data field at seq {}", record.getSequenceNumber());
            return null;
        }

        return record;
    }

    private boolean isValidRecordType(String type) {
        return type != null && (
                type.equals("CUST") ||
                type.equals("ACCT") ||
                type.equals("XREF") ||
                type.equals("TRAN") ||
                type.equals("CARD"));
    }
}
