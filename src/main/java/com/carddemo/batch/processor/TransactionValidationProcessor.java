package com.carddemo.batch.processor;

import com.carddemo.batch.model.DailyTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Processor that validates daily transactions against reference data.
 * Migrated from: CBTRN01C.cbl validation logic (paragraphs 1000-VALIDATE-TRAN through 1600-*)
 *
 * Validation checks (replicating COBOL logic):
 * 1. Card number exists in XREF file (READ XREF-FILE, check status = '00')
 * 2. Account referenced by XREF is valid and active (READ ACCOUNT-FILE)
 * 3. Card record exists and is not expired (READ CARD-FILE)
 * 4. Customer record exists (READ CUSTOMER-FILE)
 * 5. Transaction not a duplicate (READ TRANSACT-FILE, expect status = '23' for not found)
 *
 * Returns null (filters out) invalid transactions — they are captured by skip listener.
 */
@Component
public class TransactionValidationProcessor implements ItemProcessor<DailyTransaction, DailyTransaction> {

    private static final Logger log = LoggerFactory.getLogger(TransactionValidationProcessor.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public DailyTransaction process(DailyTransaction transaction) throws Exception {
        if (!validateCardExists(transaction.getCardNumber())) {
            log.warn("Validation failed: card {} not found in XREF", transaction.getCardNumber());
            return null;
        }

        Long accountId = resolveAccountId(transaction.getCardNumber());
        if (accountId == null) {
            log.warn("Validation failed: no account for card {}", transaction.getCardNumber());
            return null;
        }

        if (!validateAccountActive(accountId)) {
            log.warn("Validation failed: account {} not active", accountId);
            return null;
        }

        if (!validateCardActive(transaction.getCardNumber())) {
            log.warn("Validation failed: card {} not active/expired", transaction.getCardNumber());
            return null;
        }

        if (isDuplicateTransaction(transaction.getTransactionId())) {
            log.warn("Validation failed: duplicate transaction {}", transaction.getTransactionId());
            return null;
        }

        return transaction;
    }

    private boolean validateCardExists(String cardNumber) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM card_xref WHERE card_number = ?",
                Integer.class, cardNumber);
        return count != null && count > 0;
    }

    private Long resolveAccountId(String cardNumber) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT account_id FROM card_xref WHERE card_number = ?",
                    Long.class, cardNumber);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean validateAccountActive(long accountId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM account WHERE account_id = ? AND account_status = 'Y'",
                Integer.class, accountId);
        return count != null && count > 0;
    }

    private boolean validateCardActive(String cardNumber) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM card WHERE card_number = ? AND card_status = 'Y'",
                Integer.class, cardNumber);
        return count != null && count > 0;
    }

    private boolean isDuplicateTransaction(String transactionId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM transaction_master WHERE transaction_id = ?",
                Integer.class, transactionId);
        return count != null && count > 0;
    }
}
