package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
class SlowReactiveController {

    // Non-blocking: no thread waits during the 300 ms
    @GetMapping("/slow")
    Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(300))
                .map(t -> Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName()));
    }

    // The mistake: blocking call on the event loop
    @GetMapping("/blocking")
    Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(300);
        return Mono.just(Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName()));
    }

    // The fix: same sleep, moved off the event loop onto boundedElastic
    @GetMapping("/blocking-fixed")
    Mono<Map<String, Object>> blockingFixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(300);
                    return Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
