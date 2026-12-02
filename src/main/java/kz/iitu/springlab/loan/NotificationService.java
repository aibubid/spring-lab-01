package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    // Variant 1: loan confirmation e-mail. Takes the id, not the entity:
    // it runs on another thread, outside the caller's transaction.
    @Async
    public CompletableFuture<Void> loanConfirmed(long loanId) {
        log.info("sending confirmation for {} on {}", loanId, Thread.currentThread().getName());
        try {
            Thread.sleep(2000); // stands in for a mail server
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("confirmation for {} sent", loanId);
        return CompletableFuture.completedFuture(null);
    }

    // Broken on purpose: self-invocation bypasses the proxy, so @Async is ignored
    public void loanConfirmedSelf(long loanId) {
        loanConfirmed(loanId);
    }
}