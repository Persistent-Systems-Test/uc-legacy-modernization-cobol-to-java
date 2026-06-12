package com.carddemo.service;

import com.carddemo.model.dto.AccountDetailResponse;
import com.carddemo.model.dto.AccountUpdateRequest;
import com.carddemo.model.dto.CardSummary;
import com.carddemo.model.dto.CustomerSummary;
import com.carddemo.model.entity.Account;
import com.carddemo.model.entity.Card;
import com.carddemo.model.entity.CardCrossReference;
import com.carddemo.model.entity.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardCrossReferenceRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Replaces COACTVWC.CBL (view, 941 lines) and COACTUPC.CBL (update, 4236 lines).
 *
 * <p>COACTVWC flow:
 * <ol>
 *   <li>Get account ID from commarea (CDEMO-ACCT-ID) or screen input</li>
 *   <li>READ ACCTDAT by ACCT-ID</li>
 *   <li>READ CCXREF (cross-reference) to find XREF-CARD-NUM and XREF-CUST-ID</li>
 *   <li>READ CUSTDAT by XREF-CUST-ID for customer name</li>
 *   <li>READ CARDDAT by XREF-CARD-NUM for card info</li>
 *   <li>Populate screen fields and SEND MAP COACTVW</li>
 * </ol>
 *
 * <p>COACTUPC flow:
 * <ol>
 *   <li>READ ACCTDAT for UPDATE</li>
 *   <li>Complex validation of each field (active status Y/N, credit limits numeric >= 0,
 *       dates valid format, etc.)</li>
 *   <li>REWRITE ACCTDAT with updated values</li>
 * </ol>
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final CardCrossReferenceRepository xrefRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository,
                          CardRepository cardRepository,
                          CardCrossReferenceRepository xrefRepository,
                          CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.cardRepository = cardRepository;
        this.xrefRepository = xrefRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public AccountDetailResponse getAccount(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        List<CardCrossReference> xrefs = xrefRepository.findByAccountId(accountId);

        CustomerSummary customerSummary = null;
        if (!xrefs.isEmpty()) {
            String custId = xrefs.get(0).getCustomerId();
            customerSummary = customerRepository.findById(custId)
                    .map(c -> new CustomerSummary(
                            c.getCustomerId().trim(),
                            c.getFirstName() != null ? c.getFirstName().trim() : null,
                            c.getMiddleName() != null ? c.getMiddleName().trim() : null,
                            c.getLastName() != null ? c.getLastName().trim() : null))
                    .orElse(null);
        }

        List<Card> cards = cardRepository.findByAccountId(accountId);
        List<CardSummary> cardSummaries = cards.stream()
                .map(c -> new CardSummary(
                        c.getCardNumber().trim(),
                        c.getAccountId().trim(),
                        c.getEmbossedName() != null ? c.getEmbossedName().trim() : null,
                        c.getExpirationDate() != null ? c.getExpirationDate().trim() : null,
                        c.getActiveStatus() != null ? c.getActiveStatus().trim() : null))
                .toList();

        return new AccountDetailResponse(
                account.getAccountId().trim(),
                account.getActiveStatus() != null ? account.getActiveStatus().trim() : null,
                account.getCurrentBalance(),
                account.getCreditLimit(),
                account.getCashCreditLimit(),
                account.getOpenDate() != null ? account.getOpenDate().trim() : null,
                account.getExpirationDate() != null ? account.getExpirationDate().trim() : null,
                account.getReissueDate() != null ? account.getReissueDate().trim() : null,
                account.getCurrentCycleCredit(),
                account.getCurrentCycleDebit(),
                account.getAddressZip() != null ? account.getAddressZip().trim() : null,
                account.getGroupId() != null ? account.getGroupId().trim() : null,
                customerSummary,
                cardSummaries
        );
    }

    @Transactional
    public AccountDetailResponse updateAccount(String accountId, AccountUpdateRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        if (request.activeStatus() != null) {
            String status = request.activeStatus().toUpperCase();
            if (!"Y".equals(status) && !"N".equals(status)) {
                throw new IllegalArgumentException("Active status must be Y or N");
            }
            account.setActiveStatus(status);
        }

        if (request.creditLimit() != null) {
            if (request.creditLimit().signum() < 0) {
                throw new IllegalArgumentException("Credit limit must be >= 0");
            }
            account.setCreditLimit(request.creditLimit());
        }

        if (request.cashCreditLimit() != null) {
            if (request.cashCreditLimit().signum() < 0) {
                throw new IllegalArgumentException("Cash credit limit must be >= 0");
            }
            account.setCashCreditLimit(request.cashCreditLimit());
        }

        if (request.expirationDate() != null) {
            validateDateFormat(request.expirationDate());
            account.setExpirationDate(request.expirationDate());
        }

        if (request.reissueDate() != null) {
            validateDateFormat(request.reissueDate());
            account.setReissueDate(request.reissueDate());
        }

        if (request.groupId() != null) {
            account.setGroupId(request.groupId());
        }

        accountRepository.save(account);
        return getAccount(accountId);
    }

    @Transactional(readOnly = true)
    public List<CardSummary> getAccountCards(String accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return cardRepository.findByAccountId(accountId).stream()
                .map(c -> new CardSummary(
                        c.getCardNumber().trim(),
                        c.getAccountId().trim(),
                        c.getEmbossedName() != null ? c.getEmbossedName().trim() : null,
                        c.getExpirationDate() != null ? c.getExpirationDate().trim() : null,
                        c.getActiveStatus() != null ? c.getActiveStatus().trim() : null))
                .toList();
    }

    private void validateDateFormat(String date) {
        if (date == null || date.isBlank()) {
            return;
        }
        if (!date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException("Invalid date format. Expected YYYY-MM-DD: " + date);
        }
        try {
            java.time.LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date value: " + date);
        }
    }
}
