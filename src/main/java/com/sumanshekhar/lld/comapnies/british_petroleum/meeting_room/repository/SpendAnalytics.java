
package com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.repository;

import java.util.*;
import java.util.stream.Collectors;

public class SpendAnalytics {

    /*
     * QUESTION:
     *
     * Given a list of customer transactions, calculate the
     * total amount spent by each customer.
     *
     * Sample Input:
     *
     * Customer    Amount
     * A           100
     * B           200
     * A           300
     * C           150
     * B           100
     * A           50
     *
     * Expected Output:
     *
     * A -> 450.0
     * B -> 300.0
     * C -> 150.0
     */

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();

        // Sample data
        transactions.add(new Transaction("A", 100));
        transactions.add(new Transaction("B", 200));
        transactions.add(new Transaction("A", 300));
        transactions.add(new Transaction("C", 150));
        transactions.add(new Transaction("B", 100));
        transactions.add(new Transaction("A", 50));

        System.out.println("========== APPROACH 1: HASHMAP ==========");
        approach1(transactions);

        System.out.println("\n========== APPROACH 2: COMPUTE ==========");
        approach2(transactions);

        System.out.println("\n========== APPROACH 3: STREAMS GROUPING BY ==========");
        approach3(transactions);

        System.out.println("\n========== APPROACH 4: STREAMS TOMAP ==========");
        approach4(transactions);

        System.out.println("\n========== INTERVIEW VARIATIONS ==========");

        Map<String, Double> result = calculateSpend(transactions);

        // 1. Customer with maximum spending
        System.out.println("\n1. Maximum Spending Customer:");
        result.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(System.out::println);

        // 2. Customer with minimum spending
        System.out.println("\n2. Minimum Spending Customer:");
        result.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .ifPresent(System.out::println);

        // 3. Sort customers by spending DESC
        System.out.println("\n3. Sort By Spending DESC:");
        result.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(System.out::println);

        // 4. Top 2 customers by spending
        System.out.println("\n4. Top 2 Customers:");
        result.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(2)
                .forEach(System.out::println);

        // 5. Customers spending more than 300
        System.out.println("\n5. Customers Spending More Than 300:");
        result.entrySet().stream()
                .filter(e -> e.getValue() > 300)
                .forEach(System.out::println);

        // 6. Count transactions per customer
        System.out.println("\n6. Transaction Count Per Customer:");
        Map<String, Long> count = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.customer,
                        Collectors.counting()
                ));
        System.out.println(count);

        // 7. Average transaction amount per customer
        System.out.println("\n7. Average Transaction Amount:");
        Map<String, Double> average = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.customer,
                        Collectors.averagingDouble(t -> t.amount)
                ));
        System.out.println(average);

        // 8. Customers with at least 2 transactions
        System.out.println("\n8. Customers With At Least 2 Transactions:");
        transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.customer,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .forEach(System.out::println);

        // 9. Second-highest spending customer
        System.out.println("\n9. Second-Highest Spending Customer:");
        result.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .skip(1)
                .findFirst()
                .ifPresent(System.out::println);

        // 10. Total, count and average per customer
        System.out.println("\n10. Total, Count And Average:");

        Map<String, DoubleSummaryStatistics> statistics =
                transactions.stream()
                        .collect(Collectors.groupingBy(
                                t -> t.customer,
                                Collectors.summarizingDouble(t -> t.amount)
                        ));

        statistics.forEach((customer, stats) -> {
            System.out.println(
                    customer +
                            " -> Total: " + stats.getSum() +
                            ", Count: " + stats.getCount() +
                            ", Average: " + stats.getAverage()
            );
        });
    }

    // ==========================================
    // APPROACH 1: Traditional HashMap
    // ==========================================

    static void approach1(List<Transaction> transactions) {

        Map<String, Double> amounts = new HashMap<>();

        for (Transaction t : transactions) {
            amounts.put(
                    t.customer,
                    amounts.getOrDefault(t.customer, 0.0) + t.amount
            );
        }

        amounts.forEach((customer, amount) ->
                System.out.println(customer + " -> " + amount));
    }

    // ==========================================
    // APPROACH 2: HashMap compute()
    // ==========================================

    static void approach2(List<Transaction> transactions) {

        Map<String, Double> amounts = new HashMap<>();

        for (Transaction t : transactions) {
            amounts.compute(
                    t.customer,
                    (key, value) ->
                            (value == null ? 0.0 : value) + t.amount
            );
        }

        amounts.forEach((customer, amount) ->
                System.out.println(customer + " -> " + amount));
    }

    // ==========================================
    // APPROACH 3: Streams groupingBy()
    // ==========================================

    static void approach3(List<Transaction> transactions) {

        Map<String, Double> amounts = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.customer,
                        Collectors.summingDouble(t -> t.amount)
                ));

        amounts.forEach((customer, amount) ->
                System.out.println(customer + " -> " + amount));
    }

    // ==========================================
    // APPROACH 4: Streams toMap() with merge
    // ==========================================

    static void approach4(List<Transaction> transactions) {

        Map<String, Double> amounts = transactions.stream()
                .collect(Collectors.toMap(
                        t -> t.customer,
                        t -> t.amount,
                        Double::sum
                ));

        amounts.forEach((customer, amount) ->
                System.out.println(customer + " -> " + amount));
    }

    // ==========================================
    // REUSABLE METHOD: Calculate Total Spend
    // ==========================================

    static Map<String, Double> calculateSpend(
            List<Transaction> transactions) {

        return transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.customer,
                        Collectors.summingDouble(t -> t.amount)
                ));
    }

    // ==========================================
    // TRANSACTION MODEL
    // ==========================================

    static class Transaction {

        String customer;
        double amount;

        Transaction(String customer, double amount) {
            this.customer = customer;
            this.amount = amount;
        }
    }
}
