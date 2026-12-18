package com.companies.impetus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public class FunctionalInterfacesDemo {

    record Transaction(String user, int amount) {}

    public static void main(String[] args) {
        List<Transaction> transactions = List.of(
            new Transaction("A", 566),
            new Transaction("B", 200),
            new Transaction("A", -450),
            new Transaction("A", 100)
        );

        // 1. Predicate<T>: T -> boolean (used in filter / test)
        Predicate<Transaction> isCredit = tx -> tx.amount() > 0;
        Predicate<Transaction> isUserA = tx -> "A".equals(tx.user());
        long positiveCount = transactions.stream()
                .filter(isCredit.and(isUserA.negate()))
                .count();
        System.out.println("Positive non-A transactions: " + positiveCount);

        // 2. BiPredicate<T, U>: (T, U) -> boolean
        BiPredicate<String, Integer> hasAtLeast200 =
                (user, balance) -> user != null && balance >= 200;
        System.out.println("B has >= 200: " + hasAtLeast200.test("B", 200));

        // 3. Function<T, R>: T -> R (used in map)
        Function<Transaction, String> toLabel =
                tx -> tx.user() + ":" + tx.amount();
        List<String> labels = transactions.stream()
                .map(toLabel)
                .toList();
        System.out.println("Labels: " + labels);

        // 4. BiFunction<T, U, R>: (T, U) -> R (used in Map.merge)
        BiFunction<Integer, Integer, Integer> addAmounts = Integer::sum;

        // 5. Supplier<T>: () -> T (creates new map on demand)
        Supplier<Map<String, Integer>> mapFactory = LinkedHashMap::new;
        Map<String, Integer> balances = mapFactory.get();
        for (Transaction tx : transactions) {
            balances.merge(tx.user(), tx.amount(), addAmounts);
        }

        // 6. UnaryOperator<T>: T -> T (same input and output type)
        UnaryOperator<Integer> applyBonus = bal -> bal + 10;
        System.out.println("A balance with +10 bonus: " + applyBonus.apply(balances.get("A")));

        // 7. BinaryOperator<T>: (T, T) -> T (same-type reduction)
        BinaryOperator<Integer> sumBalances = Integer::sum;
        int totalNetCredits = transactions.stream()
                .map(Transaction::amount)
                .reduce(0, sumBalances);
        System.out.println("Total net credits: " + totalNetCredits);

        // 8. Consumer<T>: T -> void (side effect like printing)
        Consumer<String> printLine = System.out::println;
        printLine.accept("--- Net Balances ---");

        // 9. BiConsumer<T, U>: (T, U) -> void (used in Map.forEach)
        BiConsumer<String, Integer> printBalance =
                (user, balance) -> System.out.println(user + " -> " + balance);
        balances.forEach(printBalance);

        // Bonus: groupingBy + summingInt in one stream
        Map<String, Integer> streamBalances = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::user,
                        mapFactory,
                        Collectors.summingInt(Transaction::amount)
                ));
        System.out.println("Stream grouped balances: " + streamBalances);
    }
}