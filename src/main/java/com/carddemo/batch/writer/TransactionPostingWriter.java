package com.carddemo.batch.writer;

import com.carddemo.batch.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Writer that posts transactions and updates related records.
 * Migrated from: CBTRN02C.cbl (paragraphs 2700-UPDATE-TCATBAL, 2800-UPDATE-ACCOUNT-REC, 2900-WRITE-TRANSACTION-FILE)
 *
 * For each posted transaction:
 * 1. Write transaction to TRANSACT master (2900-WRITE-TRANSACTION-FILE)
 * 2. Update TCATBAL — create if not exists (2700-UPDATE-TCATBAL)
 * 3. Update account balance (2800-UPDATE-ACCOUNT-REC)
 *
 * Original COBOL uses WRITE for new TRANSACT, READ/REWRITE or WRITE for TCATBAL,
 * and READ/REWRITE for ACCOUNT.
 */
@Component
public class TransactionPostingWriter implements ItemWriter<Transaction> {

    private static final Logger log = LoggerFactory.getLogger(TransactionPostingWriter.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void write(Chunk<? extends Transaction> transactions) throws Exception {
        for (Transaction tran : transactions) {
            writeTransactionMaster(tran);
            updateTransactionCategoryBalance(tran);
            updateAccountBalance(tran);
        }
    }

    private void writeTransactionMaster(Transaction tran) {
        jdbcTemplate.update(
                "INSERT INTO transaction_master (transaction_id, account_id, transaction_type_code, " +
                "transaction_category_code, transaction_source, transaction_description, " +
                "transaction_amount, merchant_id, merchant_name, merchant_city, merchant_zip, " +
                "card_number, origin_timestamp, processed_timestamp) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                tran.getTransactionId(), tran.getAccountId(), tran.getTransactionTypeCode(),
                tran.getTransactionCategoryCode(), tran.getTransactionSource(),
                tran.getTransactionDescription(), tran.getTransactionAmount(),
                tran.getMerchantId(), tran.getMerchantName(), tran.getMerchantCity(),
                tran.getMerchantZip(), tran.getCardNumber(),
                tran.getOriginTimestamp(), tran.getProcessedTimestamp());

        log.debug("Posted transaction {} to master", tran.getTransactionId());
    }

    private void updateTransactionCategoryBalance(Transaction tran) {
        int updated = jdbcTemplate.update(
                "UPDATE transaction_category_balance SET balance = balance + ? " +
                "WHERE account_id = ? AND transaction_type_code = ? AND transaction_category_code = ?",
                tran.getTransactionAmount(), tran.getAccountId(),
                tran.getTransactionTypeCode(), tran.getTransactionCategoryCode());

        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO transaction_category_balance (account_id, transaction_type_code, " +
                    "transaction_category_code, balance) VALUES (?, ?, ?, ?)",
                    tran.getAccountId(), tran.getTransactionTypeCode(),
                    tran.getTransactionCategoryCode(), tran.getTransactionAmount());
            log.debug("Created TCATBAL record for account {} type {} cat {}",
                    tran.getAccountId(), tran.getTransactionTypeCode(), tran.getTransactionCategoryCode());
        }
    }

    private void updateAccountBalance(Transaction tran) {
        BigDecimal amount = tran.getTransactionAmount();
        if (amount == null) {
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            jdbcTemplate.update(
                    "UPDATE account SET current_balance = current_balance + ?, " +
                    "current_cycle_debit = current_cycle_debit + ? WHERE account_id = ?",
                    amount, amount, tran.getAccountId());
        } else {
            jdbcTemplate.update(
                    "UPDATE account SET current_balance = current_balance + ?, " +
                    "current_cycle_credit = current_cycle_credit + ? WHERE account_id = ?",
                    amount, amount.abs(), tran.getAccountId());
        }
    }
}
