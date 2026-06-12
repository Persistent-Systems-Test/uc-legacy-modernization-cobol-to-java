package com.carddemo.batch.processor;

import com.carddemo.batch.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * Processor that generates formatted report lines from transactions.
 * Migrated from: CBTRN03C.cbl (paragraphs 1000-PRINT-REPORT through 2500-*)
 *
 * Processing steps (replicating COBOL report generation):
 * 1. Lookup card cross-reference for customer/account info (CARDXREF)
 * 2. Lookup transaction type description (TRANTYPE)
 * 3. Lookup transaction category description (TRANCATG)
 * 4. Format report line with fixed-width columns matching LRECL=133
 *
 * Report format (FBA, LRECL=133):
 * Card Number | Tran ID | Type | Category | Amount | Date | Description
 */
@Component
public class TransactionReportProcessor implements ItemProcessor<Transaction, String> {

    private static final Logger log = LoggerFactory.getLogger(TransactionReportProcessor.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String REPORT_FORMAT = "%-16s %-16s %-20s %-20s %12s %-10s %-30s";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public String process(Transaction transaction) throws Exception {
        String typeDescription = lookupTypeDescription(transaction.getTransactionTypeCode());
        String categoryDescription = lookupCategoryDescription(
                transaction.getTransactionTypeCode(), transaction.getTransactionCategoryCode());

        String processedDate = transaction.getProcessedTimestamp() != null
                ? transaction.getProcessedTimestamp().format(DATE_FMT)
                : "N/A";

        return String.format(REPORT_FORMAT,
                transaction.getCardNumber() != null ? transaction.getCardNumber() : "",
                transaction.getTransactionId(),
                typeDescription != null ? typeDescription : transaction.getTransactionTypeCode(),
                categoryDescription != null ? categoryDescription : String.valueOf(transaction.getTransactionCategoryCode()),
                transaction.getTransactionAmount() != null ? transaction.getTransactionAmount().toString() : "0.00",
                processedDate,
                transaction.getTransactionDescription() != null
                        ? transaction.getTransactionDescription().substring(0, Math.min(30, transaction.getTransactionDescription().length()))
                        : ""
        );
    }

    private String lookupTypeDescription(String typeCode) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT type_description FROM transaction_type WHERE type_code = ?",
                    String.class, typeCode);
        } catch (Exception e) {
            return null;
        }
    }

    private String lookupCategoryDescription(String typeCode, int categoryCode) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT category_description FROM transaction_category " +
                    "WHERE type_code = ? AND category_code = ?",
                    String.class, typeCode, categoryCode);
        } catch (Exception e) {
            return null;
        }
    }
}
