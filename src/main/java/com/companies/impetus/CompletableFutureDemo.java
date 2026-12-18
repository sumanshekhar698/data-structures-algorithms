package com.companies.impetus;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class CompletableFutureDemo {

    record AccountSummary(String userId, int netCredits, int openOrders, String tier) {}

    public static void main(String[] args) {
        String userId = "A";
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            // 1. Run three independent async tasks in parallel on custom executor
            CompletableFuture<Integer> creditsFuture = CompletableFuture
                    .supplyAsync(() -> fetchNetCredits(userId), executor)
                    .orTimeout(2, TimeUnit.SECONDS)
                    .exceptionally(ex -> {
                        System.err.println("Credits fallback due to: " + ex.getMessage());
                        return 0; // Fallback default
                    });

            CompletableFuture<Integer> ordersFuture = CompletableFuture
                    .supplyAsync(() -> fetchOpenOrders(userId), executor)
                    .orTimeout(2, TimeUnit.SECONDS)
                    .exceptionally(ex -> -1);

            // Dependent step chained via thenApplyAsync (runs after tier resolves)
            CompletableFuture<String> tierFuture = CompletableFuture
                    .supplyAsync(() -> fetchTier(userId), executor)
                    .thenApply(String::toUpperCase)
                    .orTimeout(2, TimeUnit.SECONDS)
                    .exceptionally(ex -> "STANDARD");

            // 2. Combine results without blocking intermediate threads
            CompletableFuture<AccountSummary> summaryFuture = creditsFuture
                    .thenCombine(ordersFuture, (credits, orders) -> new Object[]{credits, orders})
                    .thenCombine(tierFuture, (pair, tier) ->
                            new AccountSummary(userId, (int) pair[0], (int) pair[1], tier)
                    );

            // 3. Block once at the boundary (or attach thenAccept in async web apps)
            AccountSummary summary = summaryFuture.join();
            System.out.println("Summary: " + summary);

        } finally {
            executor.shutdown();
        }
    }

    private static int fetchNetCredits(String userId) {
        simulateWork(150);
        return 566 - 450 + 100; // 216
    }

    private static int fetchOpenOrders(String userId) {
        simulateWork(200);
        return 3;
    }

    private static String fetchTier(String userId) {
        simulateWork(100);
        return "gold";
    }

    private static void simulateWork(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}