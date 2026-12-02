# Lab 13 — evidence

Student: Daniyar Aibubi, group IT1CCO-2502 IS · Variant 1 (BookService.byId · Caffeine; loan confirmation e-mail; overdue report fixedDelay 30 s; load test 300 ms · 20 · 200) · Branch: `lab13` · Spring Boot 3.4.1 (catalogue), 4.2.0 (reactive-demo) · Java 21.0.2 · oha 1.17.0 · MacBook Air, 8 CPU cores

## Task 1 — cache (Caffeine)
- `BookService.byIdCached(id)` is `@Cacheable("books")` and returns `BookDto` (a record, never the JPA entity).
- Every write path evicts: `replace`, `delete`, `archive` carry `@CacheEvict(key = "#id")`.
- Two identical `GET /api/lab13/books/1` → one `select ... from book` in the log.
- `PUT /api/lab13/books/1` → `update book`; the next GET issues `select` again and returns the new title.
- `GET /actuator/caches` → `books` → `com.github.benmanes.caffeine.cache.BoundedLocalCache$BoundedLocalManualCache`.

## Task 2 — @Async
- `POST /api/loans/1/confirm` → 0.31 s; the request runs on `http-nio-8080-exec-1`, the e-mail on `async-1`.
- `POST /api/loans/1/confirm-self` (self-invocation) → 2.10 s; both lines on `http-nio-8080-exec-3` — the call bypasses the proxy, so `@Async` is ignored.
- The remaining 0.31 s is HTTP Basic + BCrypt on a stateless API, not the e-mail: the controller starts ~135 ms after the request arrives.
- Executor: core 4, max 8, queue 50, prefix `async-`. The method takes `loanId`, not the entity.

## Task 3 — @Scheduled
- `OverdueReportJob.reportOverdueLoans()` with `fixedDelay = 30 s` (it touches the DB): `2 overdue loans (thread sched-1)` at 23:22:25, 23:22:55, 23:23:25.

## Task 4 — ceiling for the platform-thread run
Little's law: throughput = threads / latency = 20 / 0.3 s = **66.7 req/s**.
Expected p50 at concurrency 200: 200 / 66.7 ≈ **3.0 s** (2.7 s queue + 0.3 s work).

## Results (oha, warm-up `-n 500 -c 50` discarded, measured `-n 2000 -c 200`)

| Configuration                          | Concurrency | req/s | p50, ms | p99, ms | Errors |
|----------------------------------------|-------------|-------|---------|---------|--------|
| MVC, platform threads (pool of 20)     | 200         | 65.5  | 3046    | 3073    | 0      |
| MVC, virtual threads                   | 200         | 622.9 | 312     | 389     | 0      |
| WebFlux, Mono.delay                    | 200         | 635.7 | 305     | 402     | 0      |
| WebFlux, Thread.sleep on the event loop| 200         | 26.3  | 6699    | 40467   | 2      |
| WebFlux, sleep on boundedElastic       | 200         | 253.4 | 612     | 1214    | 0      |

Thread field: platform `Thread[#47,http-nio-8080-exec-1,5,main]`; virtual `VirtualThread[#57,tomcat-handler-0]/runnable@ForkJoinPool-1-worker-1`; blocking `reactor-http-nio-5`.

## Explanation (Little's law: L = λ · W)
1. With 20 platform threads and W = 0.3 s the ceiling is 20 / 0.3 = 66.7 req/s; we measured 65.5 (98 %), and p50 ≈ 3.0 s is exactly 200 in flight / 66.7 req/s — the other 180 requests wait in Tomcat's queue.
2. Virtual threads remove the pool as the limit, so L becomes the client's concurrency: 200 / 0.3 = 666.7 req/s; we measured 622.9 (93 %) with p50 312 ms — almost pure service time.
3. `Mono.delay` reaches the same ceiling (635.7 req/s) with no thread waiting at all: the 300 ms is a timer, and a handful of event-loop threads only do the short work around it.
4. `Thread.sleep` on the event loop turns the 8 Netty threads (one per core) into a pool of 8: 8 / 0.3 = 26.7 req/s predicted, 26.3 measured; the tail is unfair (p99 40 s) and 2 requests failed, because a blocked event loop also cannot accept or answer anything else.
5. `boundedElastic` recovers only part of the throughput because it is still a pool — capped at 10 × cores = 80 threads, so 80 / 0.3 = 266.7 req/s (we measured 253.4) and p50 612 ms = two 300 ms waves for 200 concurrent requests.

**Surprise:** the @Async endpoint answered in 0.31 s, not "a few ms". It is BCrypt verifying the password on every stateless HTTP Basic request; the async part itself is milliseconds (2.10 − 0.31 ≈ 1.8 s saved).

## Choice for the catalogue
Virtual threads. The catalogue is Spring MVC + JPA + Spring Security — all blocking. One property gives ~10× throughput on waiting-bound endpoints without rewriting anything. WebFlux would only pay off with a fully non-blocking stack (R2DBC instead of JPA, reactive Security), and one forgotten blocking call collapses it, as row 4 shows. With PostgreSQL behind `/api/slow` the next limit would be the HikariCP pool (10 connections by default), not threads.

> `/api/slow`, `/api/lab13/**`, `/actuator/caches` are permitted only for the lab — remove before merging to main.