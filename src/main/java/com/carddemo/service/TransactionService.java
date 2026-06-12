package com.carddemo.service;

import com.carddemo.model.dto.PageResponse;
import com.carddemo.model.dto.TransactionCreateRequest;
import com.carddemo.model.dto.TransactionDetailResponse;
import com.carddemo.model.entity.Account;
import com.carddemo.model.entity.CardCrossReference;
import com.carddemo.model.entity.Transaction;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardCrossReferenceRepository;
import com.carddemo.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Replaces COTRN00C.CBL (list, 699 lines), COTRN01C.CBL (view, 330 lines),
 * and COTRN02C.CBL (add, 783 lines).
 *
 * <p>COTRN00C: STARTBR/READNEXT/READPREV on TRANSACT VSAM. Paginates with
 * CDEMO-CT00-TRNID-FIRST/LAST tracking. PF7=prev page, PF8=next page.
 * Selecting a transaction sets CDEMO-CT00-TRN-SELECTED and XCTLs to COTRN01C.</p>
 *
 * <p>COTRN01C: READ TRANSACT by TRAN-ID (passed via commarea). Displays
 * all fields: type, category, source, desc, amount, merchant info, timestamps.</p>
 *
 * <p>COTRN02C: Add transaction flow:
 * <ol>
 *   <li>Validate card number: READ CCXREF to get XREF-ACCT-ID</li>
 *   <li>Validate date: LINK CSUTLDTC with date and format 'YYYY-MM-DD'</li>
 *   <li>Generate new TRAN-ID = max existing + 1 (padded to 16 digits)</li>
 *   <li>WRITE TRANSACT with all fields</li>
 *   <li>READ ACCTDAT, update ACCT-CURR-BAL -= TRAN-AMT, REWRITE ACCTDAT</li>
 * </ol>
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardCrossReferenceRepository xrefRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              CardCrossReferenceRepository xrefRepository,
                              AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.xrefRepository = xrefRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionDetailResponse> listTransactions(
            String cardNumber, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionId").ascending());
        Page<Transaction> txPage;

        if (cardNumber != null) {
            txPage = transactionRepository.findByCardNumber(cardNumber, pageable);
        } else {
            txPage = transactionRepository.findAll(pageable);
        }

        return new PageResponse<>(
                txPage.getContent().stream().map(this::toDetailResponse).toList(),
                txPage.getNumber(),
                txPage.getSize(),
                txPage.getTotalElements(),
                txPage.getTotalPages(),
                txPage.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public TransactionDetailResponse getTransaction(String transactionId) {
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaction not found: " + transactionId));
        return toDetailResponse(tx);
    }

    @Transactional
    public TransactionDetailResponse addTransaction(TransactionCreateRequest request) {
        CardCrossReference xref = xrefRepository.findById(request.cardNumber())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Card number not found in cross-reference: " + request.cardNumber()));

        if (request.transactionDate() != null) {
            validateDate(request.transactionDate());
        }

        String newTranId = generateTransactionId();

        Transaction tx = new Transaction();
        tx.setTransactionId(newTranId);
        tx.setTypeCode(request.typeCode());
        tx.setCategoryCode(request.categoryCode());
        tx.setSource(request.source() != null ? request.source() : "ONLINE");
        tx.setDescription(request.description());
        tx.setAmount(request.amount());
        tx.setMerchantId(request.merchantId());
        tx.setMerchantName(request.merchantName());
        tx.setMerchantCity(request.merchantCity());
        tx.setMerchantZip(request.merchantZip());
        tx.setCardNumber(request.cardNumber());
        tx.setOriginTimestamp(LocalDateTime.now());
        tx.setProcessTimestamp(LocalDateTime.now());

        transactionRepository.save(tx);

        Account account = accountRepository.findById(xref.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + xref.getAccountId()));
        account.setCurrentBalance(account.getCurrentBalance().subtract(request.amount()));
        accountRepository.save(account);

        return toDetailResponse(tx);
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

    private void validateDate(String date) {
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date. Expected YYYY-MM-DD format: " + date);
        }
    }

    private TransactionDetailResponse toDetailResponse(Transaction tx) {
        return new TransactionDetailResponse(
                tx.getTransactionId().trim(),
                tx.getTypeCode() != null ? tx.getTypeCode().trim() : null,
                tx.getCategoryCode(),
                tx.getSource() != null ? tx.getSource().trim() : null,
                tx.getDescription() != null ? tx.getDescription().trim() : null,
                tx.getAmount(),
                tx.getMerchantId() != null ? tx.getMerchantId().trim() : null,
                tx.getMerchantName() != null ? tx.getMerchantName().trim() : null,
                tx.getMerchantCity() != null ? tx.getMerchantCity().trim() : null,
                tx.getMerchantZip() != null ? tx.getMerchantZip().trim() : null,
                tx.getCardNumber() != null ? tx.getCardNumber().trim() : null,
                tx.getOriginTimestamp(),
                tx.getProcessTimestamp()
        );
    }
}
