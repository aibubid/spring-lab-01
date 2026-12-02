package kz.iitu.springlab.perf;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
class SlowController {

    // Variant 1: 300 ms. Only waits, so the measurement isolates the effect of threads.
    @GetMapping("/api/slow")
    Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(300);
        return Map.of("ok", true, "thread", Thread.currentThread().toString());
    }
}