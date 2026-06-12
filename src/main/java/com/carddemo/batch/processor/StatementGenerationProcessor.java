package com.carddemo.batch.processor;

import com.carddemo.batch.model.CardXref;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Processor that generates account statements for each card.
 * Migrated from: CBSTM03A.CBL (924 lines) with subroutine CBSTM03B.CBL
 *
 * Processing steps (replicating COBOL logic):
 * 1. For each card in XREF, look up customer and account info
 * 2. Read all transactions for this card (from sorted TRNXFILE, keyed by card number)
 * 3. Generate statement header with customer name, account number, address
 * 4. List each transaction with running balance
 * 5. Generate statement footer with totals (credits, debits, net)
 *
 * Original uses COMP/COMP-3 for running totals, 2D array for line formatting,
 * ALTER/GOTO for flow control, and calls CBSTM03B for file I/O.
 */
@Component
public class StatementGenerationProcessor implements ItemProcessor<CardXref, String> {

    private static final Logger log = LoggerFactory.getLogger(StatementGenerationProcessor.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String LINE_SEP = System.lineSeparator();
    private static final String SEPARATOR = "=" .repeat(80);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public String process(CardXref xref) throws Exception {
        StringBuilder statement = new StringBuilder();

        String customerName = lookupCustomerName(xref.getCustomerId());
        BigDecimal currentBalance = lookupAccountBalance(xref.getAccountId());
        BigDecimal creditLimit = lookupCreditLimit(xref.getAccountId());

        statement.append(SEPARATOR).append(LINE_SEP);
        statement.append(String.format("ACCOUNT STATEMENT%n"));
        statement.append(String.format("Card Number: %s%n", xref.getCardNumber()));
        statement.append(String.format("Customer: %s%n", customerName != null ? customerName : "N/A"));
        statement.append(String.format("Account: %d%n", xref.getAccountId()));
        statement.append(String.format("Credit Limit: %s%n", creditLimit != null ? creditLimit.toString() : "N/A"));
        statement.append(SEPARATOR).append(LINE_SEP);
        statement.append(String.format("%-16s %-10s %-30s %12s %12s%n",
                "TRAN ID", "DATE", "DESCRIPTION", "AMOUNT", "BALANCE"));
        statement.append("-".repeat(80)).append(LINE_SEP);

        List<Map<String, Object>> transactions = lookupTransactions(xref.getCardNumber());
        BigDecimal runningBalance = currentBalance != null ? currentBalance : BigDecimal.ZERO;

        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;

        for (Map<String, Object> tran : transactions) {
            BigDecimal amount = (BigDecimal) tran.get("transaction_amount");
            if (amount == null) {
                amount = BigDecimal.ZERO;
            }

            if (amount.compareTo(BigDecimal.ZERO) >= 0) {
                totalDebits = totalDebits.add(amount);
            } else {
                totalCredits = totalCredits.add(amount.abs());
            }
            runningBalance = runningBalance.add(amount);

            statement.append(String.format("%-16s %-10s %-30s %12s %12s%n",
                    tran.get("transaction_id"),
                    tran.get("processed_timestamp") != null ? tran.get("processed_timestamp").toString().substring(0, 10) : "",
                    truncate((String) tran.get("transaction_description"), 30),
                    amount.toString(),
                    runningBalance.toString()));
        }

        statement.append("-".repeat(80)).append(LINE_SEP);
        statement.append(String.format("Total Credits: %s  Total Debits: %s  Net: %s%n",
                totalCredits.toString(), totalDebits.toString(),
                totalDebits.subtract(totalCredits).toString()));
        statement.append(SEPARATOR).append(LINE_SEP).append(LINE_SEP);

        return statement.toString();
    }

    private String lookupCustomerName(long customerId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT CONCAT(first_name, ' ', last_name) FROM customer WHERE customer_id = ?",
                    String.class, customerId);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal lookupAccountBalance(long accountId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT current_balance FROM account WHERE account_id = ?",
                    BigDecimal.class, accountId);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal lookupCreditLimit(long accountId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT credit_limit FROM account WHERE account_id = ?",
                    BigDecimal.class, accountId);
        } catch (Exception e) {
            return null;
        }
    }

    private List<Map<String, Object>> lookupTransactions(String cardNumber) {
        return jdbcTemplate.queryForList(
                "SELECT transaction_id, transaction_description, transaction_amount, " +
                "processed_timestamp FROM transaction_master " +
                "WHERE card_number = ? ORDER BY processed_timestamp",
                cardNumber);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
