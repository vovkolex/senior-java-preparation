# Java Threading & Async — 17 Senior Interview Questions (Java 21)

Updated: 2026-12-01. Answers intentionally concise for fast revision; examples use Java 21.

## 1. Thread vs Runnable?
`Thread` represents an execution thread; `Runnable` is a task with a `void run()` method. `new Thread(task).start()` launches concurrent execution; `task.run()` runs synchronously on the caller thread. Prefer separating tasks from execution using an executor.

## 2. Runnable vs Callable?
`Runnable.run()` returns no value and cannot declare checked exceptions; `Callable<V>.call()` returns `V` and may throw checked exceptions. Executors accept both; `submit(Callable<V>)` gives a `Future<V>`.

## 3. ExecutorService execute() vs submit()?
`execute(Runnable)` returns `void`; an uncaught task exception can reach the worker thread's uncaught-exception handling. `submit(...)` returns a `Future` and captures failures for later retrieval via `get()` (which throws `ExecutionException`). If you ignore the Future, a submitted task's failure can go unnoticed. Neither call automatically propagates worker errors to the caller.

## 4. Can a main-thread try/catch catch an exception thrown inside another thread?
No. Exceptions propagate on the thread where they occur. Use `Future.get()`, `CompletableFuture.join()/get()`, error callbacks or an uncaught-exception handler. `Thread.setUncaughtExceptionHandler` can observe uncaught thread failures, but it does not transmit the exception to the parent thread.

## 5. Future vs CompletableFuture?
`Future` represents an eventual result; you typically use blocking `get()` to retrieve it. `CompletableFuture` is both a `Future` and a `CompletionStage`; it enables composition, callbacks, parallel combination, completion/error recovery, and programmatic completion. `CompletableFuture` is **not a thread**.

## 6. Future.get() vs CompletableFuture.join()?
Both wait until completion when the result is not ready. `get()` throws checked `InterruptedException` and `ExecutionException` (or `TimeoutException` for timed `get`). `join()` throws unchecked `CompletionException` (or `CancellationException` if cancelled). Respect interruption when using `get()`.

## 7. What is ForkJoinPool and work-stealing?
`ForkJoinPool` schedules tasks across workers, generally with per-worker queues; idle workers can steal tasks to balance load. Suited to divide-and-conquer CPU workloads. `CompletableFuture.supplyAsync(...)` without an executor normally uses `ForkJoinPool.commonPool()`; blocking I/O there risks starvation. Work-stealing does not magically eliminate resource constraints.

## 8. thenApply() vs thenApplyAsync()? Which executor runs the stage?
`thenApply` may execute in the thread that completes the previous stage, or in the caller if already completed; do not assume one specific thread. `thenApplyAsync` schedules the stage asynchronously (usually common pool unless you supply an executor). For control and isolation pass an explicit executor when appropriate.

## 9. exceptionally() vs handle() vs whenComplete()?
`exceptionally(ex -> fallback)` recovers only failures and returns a replacement value. `handle((value, error) -> result)` runs on either outcome and can transform or recover. `whenComplete((value, error) -> ...)` observes outcomes, usually for logging/metrics; it does not ordinarily replace an existing exception or result. If your handler throws, its dependent stage may fail.

## 10. Two CompletableFutures run in parallel; what happens if one fails?
Starting both `supplyAsync` stages happens before joining them; `join()` waits for the selected stage and throws `CompletionException` if it failed. `allOf(a,b)` completes exceptionally if any component fails (after its components complete); `thenCombine` requires both to succeed. Neither automatically cancels the other running HTTP request. Explicitly decide on partial results, failures, retries and cancellation.

## 11. How do CompletableFuture timeouts and cancellation work?
`orTimeout(t,unit)` completes exceptionally with `TimeoutException`; `completeOnTimeout(fallback,t,unit)` completes with a fallback. `cancel(true)` completes the future as cancelled but does **not guarantee interruption or termination of underlying work**. Always set actual HTTP client connect/read/request timeouts too; a Future timeout alone does not reliably stop network I/O.

## 12. Virtual threads vs a traditional fixed thread pool?
Virtual threads (stable in Java 21) are cheap Java threads suited to many blocking I/O tasks; a fixed platform-thread pool bounds concurrent platform threads and queues work. Prefer a virtual-thread-per-task executor for high-concurrency thread-per-request I/O when dependencies work correctly, while explicitly bounding DB connections, external API concurrency, and backpressure. Neither is automatically best for CPU-bound workloads.

## 13. What are green threads, and how do they differ from platform and virtual threads?
Green threads are runtime-scheduled threads rather than directly OS-scheduled. Some early Java runtimes used an M:1 green-thread model with no multicore parallelism. Modern Java platform threads typically map 1:1 onto OS threads. Java 21 virtual threads are JVM-managed and scheduled over carrier platform threads (M:N); they can exploit multiple CPUs and efficiently park for supported blocking I/O. Green threads as a general term need not always mean M:1.

## 14. Explain M:1, 1:1 and M:N threading models.
M:1 — many user-level threads share one OS thread; limited parallelism and one blocking syscall may stall them all. 1:1 — each user/platform thread maps to an OS thread; parallel execution, higher overhead. M:N — many user-level threads are scheduled over a smaller number of OS threads; supports multicore execution with cheaper user threads.

## 15. What are carrier threads, mount/unmount and pinning in Java 21?
A carrier thread is a platform thread on which a virtual thread runs when mounted. On supported blocking operations the JVM can unmount (park) the virtual thread, releasing the carrier; it later remounts to resume. In Java 21, virtual threads can be pinned during some operations such as blocking within `synchronized` or native calls, retaining carriers and harming scalability. Diagnose with JFR and relevant diagnostics. Later Java versions changed synchronized-related pinning behavior; specify the version.

## 16. Why don't virtual threads accelerate CPU-bound calculations?
Virtual threads improve *concurrency scalability for waiting tasks*, not available cores or CPU work per operation. CPU-heavy work is capped by core count and scheduling overhead. Use appropriately sized CPU executors or parallel algorithms for CPU-bound tasks, after measurement.

## 17. When would you choose virtual threads over CompletableFuture?
Virtual threads are useful for easy-to-read synchronous-style code with many blocking I/O operations; `CompletableFuture` helps compose asynchronous computations, coordinate dependent/parallel operations and recover results declaratively. They are complementary, not direct alternatives: a `CompletableFuture` task can run on a virtual-thread executor. Choose based on API contracts, cancellation semantics, complexity, observability and resource limits.

---

## Mini examples

### submit captures failure; execute does not return a result
```java
try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
    Future<?> f = pool.submit(() -> { throw new IllegalStateException("boom"); });
    try {
        f.get();
    } catch (ExecutionException e) {
        System.out.println(e.getCause()); // IllegalStateException
    }
}
```

### CompletableFuture recovery
```java
CompletableFuture<String> future =
    CompletableFuture.<String>supplyAsync(() -> {
        throw new RuntimeException("Service unavailable");
    }).exceptionally(ex -> "Fallback value");

System.out.println(future.join()); // Fallback value; no throw
```

### Parallel waits
```java
CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> slowCall(3));
CompletableFuture<String> b = CompletableFuture.supplyAsync(() -> slowCall(5));
// Both begin independently; joining a then b takes roughly 5s total,
// assuming spare executor capacity and durations measured from launch.
a.join();
b.join();
```

### Virtual thread executor
```java
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<String> f = executor.submit(() -> blockingHttpCall());
    System.out.println(f.get());
}
```

## Interview traps to memorize
- `start()` vs `run()`; `Runnable` vs `Thread`.
- `submit()` hides task failures inside a Future until observed.
- `CompletableFuture` isn't itself a thread; `join()` can block.
- `supplyAsync` without explicit executor typically uses the common pool.
- `exceptionally` recovers failure; `whenComplete` normally observes it.
- `get()` throws checked `ExecutionException`; `join()` throws unchecked `CompletionException`.
- Future cancellation does not guarantee terminating a blocked HTTP operation.
- Virtual threads do not increase DB pool capacity or CPU cores.
- Virtual-thread pinning depends on Java version, especially Java 21.

## Practice scenario
10,000 simultaneous requests each run a one-second blocking DB query, but HikariCP has 20 connections. Virtual threads reduce thread overhead and may queue efficiently while waiting, but the **database pool is the bottleneck**: no more than 20 DB operations can hold connections at once; sustainable throughput depends on query time and capacity. Limit concurrency and measure latency, queueing and timeouts.
