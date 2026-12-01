# ExecutorService: execute vs submit, exceptions, shutdown (CR-13–CR-16)
Date: 2026-12-01. Senior Java mock interview (Tesco / Vonage).

## Comparison

| Topic | execute(Runnable) | submit(Runnable / Callable<T>) |
|---|---|---|
| API | Executor.execute | ExecutorService.submit |
| Return | void | Future<?> or Future<T> |
| Result | No returned result | Callable<T> supplies a value; Runnable gives Future<?> whose get() returns null on success |
| Exception reporting | An uncaught RuntimeException/Error can reach the worker thread's UncaughtExceptionHandler (often printed to stderr); executor-specific behavior varies | Throwable is captured in the Future; get() throws ExecutionException wrapping its cause |
| Checked exceptions | Runnable.run() cannot declare checked exceptions; must handle or wrap them | Callable.call() can declare checked exceptions; they are captured and surfaced via Future.get() |
| Without Future.get() | N/A | A failure can go unnoticed unless separately observed/logged |
| Use when | Fire-and-forget work, with explicit error handling and monitoring | Need result, cancellation, completion status, or exception observation |

**Correction to earlier wording:** It is false that submit handles *only checked* exceptions or execute handles *only unchecked* exceptions. Both can execute code that fails with unchecked exceptions. submit wraps task outcomes (including checked exceptions from Callable) in Future. execute has no Future and uncaught runtime failures can escape the task.

Note: submit() returns Future, **not CompletableFuture**. CompletableFuture is a distinct API.

## Illustrative code

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
try {
    executor.execute(() -> {
        throw new IllegalStateException("execute failed");
    }); // Typically reported by worker's uncaught exception handling.

    Future<Integer> future = executor.submit(() -> {
        throw new IllegalArgumentException("submit failed");
    }); // Exception is captured, not automatically printed.

    try {
        Integer result = future.get();
    } catch (ExecutionException e) {
        System.err.println("Task failed: " + e.getCause());
    }
} finally {
    executor.shutdown();
}
```

In a single-thread ThreadPoolExecutor, an execute() task throwing an uncaught RuntimeException typically terminates its worker thread; the pool creates a replacement worker for queued work. With submit(), FutureTask captures the exception and the worker is usually reused. In both cases the next queued task can run.

## Shutdown semantics

- shutdown(): refuses new submissions but allows submitted/queued tasks to finish; **returns immediately**.
- awaitTermination(timeout, unit): waits until all tasks finish after shutdown, until timeout, or interruption; returns boolean.
- shutdownNow(): attempts to interrupt running tasks and returns queued tasks not started; does **not** guarantee forced termination.
- Blocking calls like Thread.sleep() throw InterruptedException on interrupt and normally clear the interrupt status; either propagate the exception or restore it with Thread.currentThread().interrupt() and exit.
- For a CPU-bound infinite loop, check Thread.currentThread().isInterrupted() regularly or use a cancellation flag; otherwise shutdownNow() cannot reliably stop it.
- For critical orders, graceful in-memory shutdown does not ensure durability; use durable queue/store, idempotency, recovery.

```java
executor.shutdown();
try {
    if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
        executor.shutdownNow();
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
            System.err.println("Executor did not terminate");
        }
    }
} catch (InterruptedException e) {
    executor.shutdownNow();
    Thread.currentThread().interrupt();
}
```

## Mock interview progress

- CR-08: Deadlock; consistent lock ordering.
- CR-09: ReentrantLock lock() vs tryLock(), retries and releasing locks.
- CR-10: volatile count++ is not atomic; AtomicInteger vs LongAdder.
- CR-11: volatile stop flag; busy waiting; queue/interrupt.
- CR-12: sleep vs wait vs BlockingQueue.take; only Object.wait releases its object's monitor, and guard wait with while for spurious wakeups.
- CR-12.5: graceful shutdown with ExecutorService.
- CR-13: shutdownNow() uses interruption, not forced stopping.
- CR-14: sleep interruption clears status; restore flag or exit; Thread.interrupted() checks and clears, isInterrupted() doesn't clear.
- CR-15: corrected error handling for execute/submit and shutdown vs awaitTermination.
- CR-16: **pending independent response**: single-thread executor, failed first task, whether error prints, second task runs, and whether worker is replaced.

## Review targets
1. Explain execute/submit vs checked/unchecked exceptions without implying only one class is handled.
2. Demonstrate submit() failure with and without Future.get(); distinguish Future from CompletableFuture.
3. Explain execute() worker replacement and submit() FutureTask behavior.
4. Explain shutdown, awaitTermination, shutdownNow and interrupt-aware cancellation.
