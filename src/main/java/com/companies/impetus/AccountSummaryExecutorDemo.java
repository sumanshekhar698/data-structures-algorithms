package com.companies.impetus;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class AccountSummaryExecutorDemo {

    record AccountSummary(String userId, int netCredits, int openOrders, String tier) {}

    public static void main(String[] args) {
        String userId = "A";

        // Fixed pool of 3 threads for 3 independent tasks
        ExecutorService executor = Executors.newFixedThreadPool(3);

        Callable<Integer> creditTask = () -> {
            simulateWork(150);
            return 566 - 450 + 100; // 216
        };

        Callable<Integer> ordersTask = () -> {
            simulateWork(200);
            return 3;
        };

        Callable<String> tierTask = () -> {
            simulateWork(100);
            return "GOLD";
        };


        try {
            Future<Integer> creditFuture = executor.submit(creditTask);
            Future<Integer> ordersFuture = executor.submit(ordersTask);
            Future<String> tierFuture = executor.submit(tierTask);

            // Wait up to 2 seconds for each result to avoid hanging indefinitely
            int netCredits = creditFuture.get(2, TimeUnit.SECONDS);
            int openOrders = ordersFuture.get(2, TimeUnit.SECONDS);
            String tier = tierFuture.get(2, TimeUnit.SECONDS);

            AccountSummary summary = new AccountSummary(userId, netCredits, openOrders, tier);
            System.out.println("Summary: " + summary);

        } catch (TimeoutException e) {
            System.err.println("Timed out waiting for downstream services");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Current thread was interrupted");
        } catch (ExecutionException e) {
            // Unwrap the actual exception thrown inside Callable
            System.err.println("Task failed: " + e.getCause().getMessage());
        } finally {
            shutdownGracefully(executor);
        }
    }

    private static void simulateWork(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void shutdownGracefully(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}