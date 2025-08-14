package com.example.bank.store;

import com.example.bank.domain.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class AccountStore {
    private final Map<String, Account> byId = new HashMap<>();

    public AccountStore() {
        // каждому пользователю по одному счёту в RUB
        create(new Account("user1", AccountType.CHECKING, Currency.getInstance("RUB"))).setBalance(new BigDecimal("10000"));
        create(new Account("user2", AccountType.SAVINGS,  Currency.getInstance("RUB"))).setBalance(new BigDecimal("5000"));
        create(new Account("admin", AccountType.CHECKING, Currency.getInstance("RUB"))).setBalance(new BigDecimal("100000"));
    }

    public Account create(Account acc) { byId.put(acc.getId(), acc);
        return acc;
    }

    public Optional<Account> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Account> findByOwner(String login) {
        return byId.values().stream().filter(a -> a.getOwnerLogin().equals(login)).collect(Collectors.toList());
    }

    public Collection<Account> all() {
        return byId.values();
    }
}
