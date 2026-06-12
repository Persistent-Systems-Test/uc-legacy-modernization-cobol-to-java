package com.carddemo.service;

import com.carddemo.model.dto.CardDetailResponse;
import com.carddemo.model.dto.CardSummary;
import com.carddemo.model.dto.CardUpdateRequest;
import com.carddemo.model.dto.CustomerSummary;
import com.carddemo.model.dto.PageResponse;
import com.carddemo.model.entity.Card;
import com.carddemo.model.entity.CardCrossReference;
import com.carddemo.repository.CardCrossReferenceRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Replaces COCRDLIC.CBL (list, 1459 lines), COCRDSLC.CBL (search, 887 lines),
 * and COCRDUPC.CBL (update, 1560 lines).
 *
 * <p>COCRDLIC: STARTBR/READNEXT/ENDBR on CARDDAT with CARDAIX alternate index.
 * Pagination via PF7/PF8, tracks first/last card number per page in commarea
 * (CDEMO-CC00-CARD-NUM-FIRST/LAST). Up to 7 records per screen page.</p>
 *
 * <p>COCRDSLC: Browse CARDDAT with account ID / card number filters.
 * Uses STARTBR with partial key matching.</p>
 *
 * <p>COCRDUPC: READ CARDDAT for UPDATE, READ CUSTDAT via CCXREF for display,
 * validate fields (embossed name, expiration date, active status), REWRITE CARDDAT.</p>
 */
@Service
public class CardService {

    private final CardRepository cardRepository;
    private final CardCrossReferenceRepository xrefRepository;
    private final CustomerRepository customerRepository;

    public CardService(CardRepository cardRepository,
                       CardCrossReferenceRepository xrefRepository,
                       CustomerRepository customerRepository) {
        this.cardRepository = cardRepository;
        this.xrefRepository = xrefRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CardSummary> listCards(String accountId, String cardNumber,
                                               int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cardNumber").ascending());
        Page<Card> cardPage;

        if (accountId != null && cardNumber != null) {
            cardPage = cardRepository.findByAccountIdAndCardNumberStartingWith(
                    accountId, cardNumber, pageable);
        } else if (accountId != null) {
            cardPage = cardRepository.findByAccountId(accountId, pageable);
        } else if (cardNumber != null) {
            cardPage = cardRepository.findByCardNumberStartingWith(cardNumber, pageable);
        } else {
            cardPage = cardRepository.findAll(pageable);
        }

        return new PageResponse<>(
                cardPage.getContent().stream().map(this::toCardSummary).toList(),
                cardPage.getNumber(),
                cardPage.getSize(),
                cardPage.getTotalElements(),
                cardPage.getTotalPages(),
                cardPage.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public CardDetailResponse getCard(String cardNum) {
        Card card = cardRepository.findById(cardNum)
                .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardNum));

        CustomerSummary customer = xrefRepository.findById(cardNum)
                .map(CardCrossReference::getCustomerId)
                .flatMap(customerRepository::findById)
                .map(c -> new CustomerSummary(
                        c.getCustomerId().trim(),
                        c.getFirstName() != null ? c.getFirstName().trim() : null,
                        c.getMiddleName() != null ? c.getMiddleName().trim() : null,
                        c.getLastName() != null ? c.getLastName().trim() : null))
                .orElse(null);

        return new CardDetailResponse(
                card.getCardNumber().trim(),
                card.getAccountId().trim(),
                card.getCvvCode(),
                card.getEmbossedName() != null ? card.getEmbossedName().trim() : null,
                card.getExpirationDate() != null ? card.getExpirationDate().trim() : null,
                card.getActiveStatus() != null ? card.getActiveStatus().trim() : null,
                customer
        );
    }

    @Transactional
    public CardDetailResponse updateCard(String cardNum, CardUpdateRequest request) {
        Card card = cardRepository.findById(cardNum)
                .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardNum));

        if (request.embossedName() != null) {
            card.setEmbossedName(request.embossedName());
        }

        if (request.expirationDate() != null) {
            if (!request.expirationDate().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                throw new IllegalArgumentException(
                        "Invalid expiration date format. Expected YYYY-MM-DD");
            }
            card.setExpirationDate(request.expirationDate());
        }

        if (request.activeStatus() != null) {
            String status = request.activeStatus().toUpperCase();
            if (!"Y".equals(status) && !"N".equals(status)) {
                throw new IllegalArgumentException("Active status must be Y or N");
            }
            card.setActiveStatus(status);
        }

        cardRepository.save(card);
        return getCard(cardNum);
    }

    private CardSummary toCardSummary(Card card) {
        return new CardSummary(
                card.getCardNumber().trim(),
                card.getAccountId().trim(),
                card.getEmbossedName() != null ? card.getEmbossedName().trim() : null,
                card.getExpirationDate() != null ? card.getExpirationDate().trim() : null,
                card.getActiveStatus() != null ? card.getActiveStatus().trim() : null
        );
    }
}
