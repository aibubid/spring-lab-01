package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);
    private final NotificationService notifications;

    LoanController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @PostMapping("/{id}/confirm")
    ResponseEntity<Void> confirm(@PathVariable long id) {
        log.info("confirm request for {} on {}", id, Thread.currentThread().getName());
        notifications.loanConfirmed(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/confirm-self")
    ResponseEntity<Void> confirmSelf(@PathVariable long id) {
        log.info("confirm-self request for {} on {}", id, Thread.currentThread().getName());
        notifications.loanConfirmedSelf(id);
        return ResponseEntity.accepted().build();
    }
}