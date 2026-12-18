package com.companies.impetus;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.stream.IntStream;

public class VirtualThreadsGoodExample {

    // Rate-limit downstream DB/API connections so 100+ virtual threads don't overwhelm it
    private static final Semaphore DOWNSTREAM_LIMIT = new Semaphore(25);

    public static void main(String[] args) throws Exception {
        Instant start = Instant.now();

        // Creates a new lightweight virtual thread per task (auto-closes & waits on exit)
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            List<Callable<Integer>> tasks = IntStream.rangeClosed(1, 100)
                    .<Callable<Integer>>mapToObj(userId -> () -> fetchAndComputeCredits(userId))
                    .toList();

            // Submits all 100 tasks concurrently and waits for all Futures to complete
            List<Future<Integer>> results = executor.invokeAll(tasks);

            int totalCredits = 0;
            for (Future<Integer> future : results) {
                totalCredits += future.get();
            }

            long elapsedMs = Duration.between(start, Instant.now()).toMillis();
            System.out.println("Processed 100 users | Total credits: " + totalCredits);
            System.out.println("Total wall time: " + elapsedMs + " ms");
        }
    }

    private static int fetchAndComputeCredits(int userId) throws InterruptedException {
        // Backpressure: cap simultaneous calls to external service/DB at 25
        DOWNSTREAM_LIMIT.acquire();
        try {
            // Simulates blocking network/DB I/O (200 ms).
            // The virtual thread unmounts from its carrier thread during sleep.
            Thread.sleep(Duration.ofMillis(200));
            return 216;
        } finally {
            DOWNSTREAM_LIMIT.release();
        }
    }
}