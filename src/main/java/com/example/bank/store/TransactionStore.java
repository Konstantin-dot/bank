package com.example.bank.store;

import com.example.bank.domain.Transaction;

import java.util.*;
import java.util.stream.Collectors;

public class TransactionStore {
    private final Map<String, List<Transaction>> byAccount = new HashMap<>();

    public void add(Transaction tx) {
        byAccount.computeIfAbsent(tx.getAccountId(), k -> new ArrayList<>()).add(tx);
    }

    public List<Transaction> lastN(String accountId, int n) {
        List<Transaction> list = byAccount.getOrDefault(accountId, List.of());
        int from = Math.max(0, list.size() - n);
        return list.subList(from, list.size());
    }

    public List<Transaction> allFor(String accountId) {
        return byAccount.getOrDefault(accountId, List.of()).stream().collect(Collectors.toList());
    }
}
