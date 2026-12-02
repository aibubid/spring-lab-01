package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@Component
class OverdueReportJob {

    private static final Logger log = LoggerFactory.getLogger(OverdueReportJob.class);
    private final LoanRepository loans;

    OverdueReportJob(LoanRepository loans) {
        this.loans = loans;
    }

    // Variant 1: overdue report, fixedDelay 30 s (touches the DB -> fixedDelay, not fixedRate)
    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.SECONDS)
    void reportOverdueLoans() {
        long n = loans.countByDueDateBeforeAndReturnedFalse(LocalDate.now());
        log.info("{} overdue loans (thread {})", n, Thread.currentThread().getName());
    }
}