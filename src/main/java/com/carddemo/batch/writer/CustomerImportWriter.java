package com.carddemo.batch.writer;

import com.carddemo.batch.model.ExportRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Writer that routes imported records to their respective target tables.
 * Migrated from: CBIMPORT.cbl (paragraphs 3000-WRITE-CUSTOMER through 3400-WRITE-CARD)
 *
 * Routes by record type:
 * - CUST → customer table (CUSTOUT in COBOL)
 * - ACCT → account table (ACCTOUT in COBOL)
 * - XREF → card_xref table (XREFOUT in COBOL)
 * - TRAN → transaction_master table (TRNXOUT in COBOL)
 * - CARD → card table (CARDOUT in COBOL)
 *
 * Original COBOL writes to separate sequential output files;
 * migrated to direct database inserts with upsert semantics.
 */
@Component
public class CustomerImportWriter implements ItemWriter<ExportRecord> {

    private static final Logger log = LoggerFactory.getLogger(CustomerImportWriter.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void write(Chunk<? extends ExportRecord> records) throws Exception {
        for (ExportRecord record : records) {
            switch (record.getRecordType()) {
                case "CUST" -> importCustomer(record);
                case "ACCT" -> importAccount(record);
                case "XREF" -> importXref(record);
                case "TRAN" -> importTransaction(record);
                case "CARD" -> importCard(record);
                default -> log.warn("Unknown record type: {}", record.getRecordType());
            }
        }
    }

    private void importCustomer(ExportRecord record) {
        jdbcTemplate.update(
                "INSERT INTO customer (customer_id, first_name, last_name) VALUES (?, ?, ?) " +
                "ON CONFLICT (customer_id) DO UPDATE SET first_name = EXCLUDED.first_name, last_name = EXCLUDED.last_name",
                Long.parseLong(record.getCustomerId().trim()),
                extractField(record.getData(), 0, 25),
                extractField(record.getData(), 50, 75));
        log.debug("Imported customer {}", record.getCustomerId());
    }

    private void importAccount(ExportRecord record) {
        jdbcTemplate.update(
                "INSERT INTO account (account_id) VALUES (?) ON CONFLICT (account_id) DO NOTHING",
                Long.parseLong(extractField(record.getData(), 0, 11).trim()));
        log.debug("Imported account for customer {}", record.getCustomerId());
    }

    private void importXref(ExportRecord record) {
        jdbcTemplate.update(
                "INSERT INTO card_xref (card_number, customer_id, account_id) VALUES (?, ?, ?) " +
                "ON CONFLICT (card_number) DO NOTHING",
                extractField(record.getData(), 0, 16),
                Long.parseLong(record.getCustomerId().trim()),
                Long.parseLong(extractField(record.getData(), 16, 27).trim()));
        log.debug("Imported xref for customer {}", record.getCustomerId());
    }

    private void importTransaction(ExportRecord record) {
        jdbcTemplate.update(
                "INSERT INTO transaction_master (transaction_id, account_id) VALUES (?, ?) " +
                "ON CONFLICT (transaction_id) DO NOTHING",
                extractField(record.getData(), 0, 16),
                Long.parseLong(extractField(record.getData(), 16, 27).trim()));
        log.debug("Imported transaction for customer {}", record.getCustomerId());
    }

    private void importCard(ExportRecord record) {
        jdbcTemplate.update(
                "INSERT INTO card (card_number, customer_id, account_id) VALUES (?, ?, ?) " +
                "ON CONFLICT (card_number) DO NOTHING",
                extractField(record.getData(), 0, 16),
                Long.parseLong(record.getCustomerId().trim()),
                Long.parseLong(extractField(record.getData(), 16, 27).trim()));
        log.debug("Imported card for customer {}", record.getCustomerId());
    }

    private String extractField(String data, int start, int end) {
        if (data == null || data.length() < end) {
            return "";
        }
        return data.substring(start, end).trim();
    }
}
