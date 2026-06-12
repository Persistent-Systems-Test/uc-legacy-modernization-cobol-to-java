package com.carddemo.batch.writer;

import com.carddemo.batch.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Writer that persists interest transactions and updates account balances.
 * Migrated from: CBACT04C.cbl (paragraphs 2000-WRITE-TRANSACTION, 3000-UPDATE-ACCOUNT)
 *
 * For each interest transaction:
 * 1. Write interest transaction to TRANSACT output (sequential in COBOL, INSERT in Java)
 * 2. Update account balance with accrued interest amount
 */
@Component
public class InterestTransactionWriter implements ItemWriter<Transaction> {

    private static final Logger log = LoggerFactory.getLogger(InterestTransactionWriter.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void write(Chunk<? extends Transaction> transactions) throws Exception {
        for (Transaction tran : transactions) {
            jdbcTemplate.update(
                    "INSERT INTO transaction_master (transaction_id, account_id, transaction_type_code, " +
                    "transaction_category_code, transaction_source, transaction_description, " +
                    "transaction_amount, card_number, origin_timestamp, processed_timestamp) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    tran.getTransactionId(), tran.getAccountId(), tran.getTransactionTypeCode(),
                    tran.getTransactionCategoryCode(), tran.getTransactionSource(),
                    tran.getTransactionDescription(), tran.getTransactionAmount(),
                    tran.getCardNumber(), tran.getOriginTimestamp(), tran.getProcessedTimestamp());

            jdbcTemplate.update(
                    "UPDATE account SET current_balance = current_balance + ? WHERE account_id = ?",
                    tran.getTransactionAmount(), tran.getAccountId());

            log.debug("Interest transaction {} posted: account={}, amount={}",
                    tran.getTransactionId(), tran.getAccountId(), tran.getTransactionAmount());
        }
    }
}
