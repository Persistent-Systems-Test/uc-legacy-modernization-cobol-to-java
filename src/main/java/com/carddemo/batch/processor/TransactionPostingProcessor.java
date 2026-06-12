package com.carddemo.batch.processor;

import com.carddemo.batch.model.DailyTransaction;
import com.carddemo.batch.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Processor that posts validated daily transactions.
 * Migrated from: CBTRN02C.cbl (paragraphs 2000-POST-TRANSACTION through 2900-*)
 *
 * Processing steps (replicating COBOL 2000-POST-TRANSACTION):
 * 1. Map DailyTransaction fields to Transaction record
 * 2. Resolve account ID from XREF via card number
 * 3. Generate DB2 format timestamp for TRAN-PROC-TS
 * 4. Prepare Transaction for writing (2900-WRITE-TRANSACTION-FILE)
 *
 * Account balance update and TCATBAL update are handled by TransactionPostingWriter
 * to maintain transactional integrity across the chunk.
 */
@Component
public class TransactionPostingProcessor implements ItemProcessor<DailyTransaction, Transaction> {

    private static final Logger log = LoggerFactory.getLogger(TransactionPostingProcessor.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Transaction process(DailyTransaction dailyTran) throws Exception {
        Long accountId = resolveAccountId(dailyTran.getCardNumber());
        if (accountId == null) {
            log.error("Cannot resolve account for card {}, rejecting", dailyTran.getCardNumber());
            throw new IllegalStateException(
                    "XREF lookup failed for card: " + dailyTran.getCardNumber());
        }

        Transaction transaction = new Transaction();
        transaction.setTransactionId(dailyTran.getTransactionId());
        transaction.setAccountId(accountId);
        transaction.setTransactionTypeCode(dailyTran.getTransactionTypeCode());
        transaction.setTransactionCategoryCode(dailyTran.getTransactionCategoryCode());
        transaction.setTransactionSource(dailyTran.getTransactionSource());
        transaction.setTransactionDescription(dailyTran.getTransactionDescription());
        transaction.setTransactionAmount(dailyTran.getTransactionAmount());
        transaction.setMerchantId(dailyTran.getMerchantId());
        transaction.setMerchantName(dailyTran.getMerchantName());
        transaction.setMerchantCity(dailyTran.getMerchantCity());
        transaction.setMerchantZip(dailyTran.getMerchantZip());
        transaction.setCardNumber(dailyTran.getCardNumber());
        transaction.setOriginTimestamp(dailyTran.getOriginTimestamp());
        transaction.setProcessedTimestamp(LocalDateTime.now());

        return transaction;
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
}
