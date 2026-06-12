package com.carddemo.batch.processor;

import com.carddemo.batch.model.PendingAuthorization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Processor for purging expired pending authorizations.
 * Migrated from: CBPAUP0C.cbl (IMS DLI program)
 *
 * Original IMS DLI logic:
 * - GU (Get Unique) to position on first segment
 * - GN (Get Next) to iterate through PENDING-AUTH segments
 * - Check expiration date against current system date
 * - DLET (Delete) expired segments
 *
 * Migrated to chunk-oriented processing:
 * - Reader already filters expired records via SQL WHERE clause
 * - Processor performs any additional validation
 * - Writer executes the DELETE
 */
@Component
public class PendingAuthPurgeProcessor implements ItemProcessor<PendingAuthorization, PendingAuthorization> {

    private static final Logger log = LoggerFactory.getLogger(PendingAuthPurgeProcessor.class);

    @Override
    public PendingAuthorization process(PendingAuthorization auth) throws Exception {
        if (auth.getExpirationTimestamp() == null) {
            log.warn("Authorization {} has null expiration, skipping", auth.getAuthorizationId());
            return null;
        }

        if (auth.getExpirationTimestamp().isAfter(LocalDateTime.now())) {
            log.debug("Authorization {} not yet expired, skipping", auth.getAuthorizationId());
            return null;
        }

        log.info("Purging expired authorization: id={}, card={}, amount={}, expired={}",
                auth.getAuthorizationId(), auth.getCardNumber(),
                auth.getAmount(), auth.getExpirationTimestamp());

        return auth;
    }
}
