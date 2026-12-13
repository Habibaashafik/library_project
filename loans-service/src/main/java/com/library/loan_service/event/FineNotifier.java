package com.library.loan_service.event;

import com.library.loan_service.client.FineClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;


@Component
public class FineNotifier {

    private static final Logger log = LoggerFactory.getLogger(FineNotifier.class);

    private final FineClient fineClient;
    private final String internalApiKey;

    public FineNotifier(FineClient fineClient, @Value("${security.internal.api-key}") String internalApiKey) {
        this.fineClient = fineClient;
        this.internalApiKey = internalApiKey;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLateReturn(LateReturnConfirmedEvent event) {
        try {
            fineClient.calculateFine(event.loanId(), internalApiKey);
            log.info("Fines Service notified for late loan {}", event.loanId());
        } catch (RuntimeException e) {
            log.error("Return of loan {} is confirmed but the fine was NOT created. "
                    + "Call POST /internal/fines/loans/{}/calculate again once Fines Service is up.",
                    event.loanId(), event.loanId(), e);
        }
    }
}
