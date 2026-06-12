package com.carddemo.batch.processor;

import com.carddemo.batch.model.Transaction;
import com.carddemo.batch.model.TransactionCategoryBalance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Processor that calculates interest on transaction category balances.
 * Migrated from: CBACT04C.cbl (paragraphs 1000-TCATBAL-PROCESS through 3000-*)
 *
 * Processing steps (replicating COBOL logic):
 * 1. Read disclosure group for the account's group + type + category (DISCGRP lookup)
 * 2. Get annual interest rate from disclosure group
 * 3. Calculate daily interest: balance * (annual_rate / 365)
 * 4. Apply minimum charge if calculated interest is below threshold
 * 5. Create interest transaction record with type 'IN' (interest)
 *
 * Returns null if balance is zero or negative (no interest on credits).
 * The PARM date from JCL is replaced by job parameter 'processingDate'.
 */
@Component
public class InterestCalculationProcessor implements ItemProcessor<TransactionCategoryBalance, Transaction> {

    private static final Logger log = LoggerFactory.getLogger(InterestCalculationProcessor.class);
    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${batch.interest.days-in-period:30}")
    private int daysInPeriod;

    @Override
    public Transaction process(TransactionCategoryBalance tcb) throws Exception {
        if (tcb.getBalance() == null || tcb.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal interestRate = lookupInterestRate(tcb.getAccountId(),
                tcb.getTransactionTypeCode(), tcb.getTransactionCategoryCode());
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        BigDecimal dailyRate = interestRate.divide(ONE_HUNDRED, 10, RoundingMode.HALF_UP)
                .divide(DAYS_IN_YEAR, 10, RoundingMode.HALF_UP);
        BigDecimal interestAmount = tcb.getBalance()
                .multiply(dailyRate)
                .multiply(new BigDecimal(daysInPeriod))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal minimumCharge = lookupMinimumCharge(tcb.getAccountId(),
                tcb.getTransactionTypeCode(), tcb.getTransactionCategoryCode());
        if (minimumCharge != null && interestAmount.compareTo(minimumCharge) < 0) {
            interestAmount = minimumCharge;
        }

        Transaction interestTran = new Transaction();
        interestTran.setTransactionId(generateTransactionId());
        interestTran.setAccountId(tcb.getAccountId());
        interestTran.setTransactionTypeCode("IN");
        interestTran.setTransactionCategoryCode(tcb.getTransactionCategoryCode());
        interestTran.setTransactionSource("SYS");
        interestTran.setTransactionDescription("INTEREST CHARGE");
        interestTran.setTransactionAmount(interestAmount);
        interestTran.setOriginTimestamp(LocalDateTime.now());
        interestTran.setProcessedTimestamp(LocalDateTime.now());

        String cardNumber = lookupCardNumber(tcb.getAccountId());
        interestTran.setCardNumber(cardNumber);

        log.debug("Calculated interest {} for account {} type {} cat {}",
                interestAmount, tcb.getAccountId(), tcb.getTransactionTypeCode(),
                tcb.getTransactionCategoryCode());

        return interestTran;
    }

    private BigDecimal lookupInterestRate(long accountId, String typeCode, int categoryCode) {
        try {
            String groupId = jdbcTemplate.queryForObject(
                    "SELECT group_id FROM account WHERE account_id = ?",
                    String.class, accountId);
            return jdbcTemplate.queryForObject(
                    "SELECT interest_rate FROM disclosure_group " +
                    "WHERE account_group_id = ? AND transaction_type_code = ? AND transaction_category_code = ?",
                    BigDecimal.class, groupId, typeCode, categoryCode);
        } catch (Exception e) {
            log.warn("Interest rate not found for account {}, type {}, cat {}", accountId, typeCode, categoryCode);
            return null;
        }
    }

    private BigDecimal lookupMinimumCharge(long accountId, String typeCode, int categoryCode) {
        try {
            String groupId = jdbcTemplate.queryForObject(
                    "SELECT group_id FROM account WHERE account_id = ?",
                    String.class, accountId);
            return jdbcTemplate.queryForObject(
                    "SELECT minimum_charge FROM disclosure_group " +
                    "WHERE account_group_id = ? AND transaction_type_code = ? AND transaction_category_code = ?",
                    BigDecimal.class, groupId, typeCode, categoryCode);
        } catch (Exception e) {
            return null;
        }
    }

    private String lookupCardNumber(long accountId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT card_number FROM card_xref WHERE account_id = ? LIMIT 1",
                    String.class, accountId);
        } catch (Exception e) {
            return "0000000000000000";
        }
    }

    private String generateTransactionId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}
