package com.carddemo.service;

import com.carddemo.model.dto.BillPaymentRequest;
import com.carddemo.model.dto.BillPaymentResponse;
import com.carddemo.model.entity.Account;
import com.carddemo.model.entity.Transaction;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Replaces COBIL00C.CBL — Bill payment (572 lines).
 *
 * <p>Original COBOL flow:
 * <ol>
 *   <li>Display current account balance via CXACAIX (account cross-reference index)</li>
 *   <li>User confirms payment (CONF-PAY-FLG Y/N)</li>
 *   <li>On confirmation:
 *     <ul>
 *       <li>Generate new transaction ID (max existing + 1)</li>
 *       <li>WRITE TRANSACT with type 'BP' (bill payment), amount = current balance</li>
 *       <li>READ ACCTDAT, set ACCT-CURR-BAL = 0, REWRITE ACCTDAT</li>
 *     </ul>
 *   </li>
 *   <li>Display "Payment successful" or return to previous screen</li>
 * </ol>
 */
@Service
public class BillingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public BillingService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public BillPaymentResponse payBill(BillPaymentRequest request) {
        if (!request.confirmed()) {
            throw new IllegalArgumentException("Payment must be confirmed");
        }

        Account account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + request.accountId()));

        BigDecimal previousBalance = account.getCurrentBalance();
        if (previousBalance == null || previousBalance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("No outstanding balance to pay");
        }

        String newTranId = generateTransactionId();

        Transaction paymentTx = new Transaction();
        paymentTx.setTransactionId(newTranId);
        paymentTx.setTypeCode("BP");
        paymentTx.setCategoryCode(0);
        paymentTx.setSource("ONLINE");
        paymentTx.setDescription("Bill Payment - Full Balance");
        paymentTx.setAmount(previousBalance);
        paymentTx.setCardNumber("");
        paymentTx.setOriginTimestamp(LocalDateTime.now());
        paymentTx.setProcessTimestamp(LocalDateTime.now());
        transactionRepository.save(paymentTx);

        account.setCurrentBalance(BigDecimal.ZERO);
        accountRepository.save(account);

        return new BillPaymentResponse(
                newTranId,
                account.getAccountId().trim(),
                previousBalance,
                previousBalance,
                BigDecimal.ZERO,
                paymentTx.getProcessTimestamp()
        );
    }

    private String generateTransactionId() {
        return transactionRepository.findMaxTransactionId()
                .map(maxId -> {
                    try {
                        long nextId = Long.parseLong(maxId.trim()) + 1;
                        return String.format("%016d", nextId);
                    } catch (NumberFormatException e) {
                        return String.format("%016d", 1L);
                    }
                })
                .orElse(String.format("%016d", 1L));
    }
}
