package com.companies.impetus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserCredits {

    record Transaction(String user, int amount) {}

    public static Map<String, Integer> calculateNetBalances(List<Transaction> transactions) {
        Map<String, Integer> balances = new LinkedHashMap<>();

        for (Transaction tx : transactions) {
            balances.merge(tx.user(), tx.amount(), Integer::sum);
        }

        return balances;
    }

    public static Map<String, Integer> calculateNetBalances2(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::user,
                        LinkedHashMap::new,
                        Collectors.summingInt(Transaction::amount)
                ));
    }

    public static void main(String[] args) {
        List<Transaction> credits = List.of(
            new Transaction("A", 566),
            new Transaction("B", 200),
            new Transaction("A", -450),
            new Transaction("A", 100)
        );

        Map<String, Integer> netAmounts = calculateNetBalances(credits);

        netAmounts.forEach((user, balance) ->
            System.out.println(user + ": " + balance)
        );
    }
}


