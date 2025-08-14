package com.example.bank.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

public class Account {
    private final String id = UUID.randomUUID().toString();
    private final String ownerLogin;
    private final AccountType type;
    private final Currency currency;
    private BigDecimal balance = BigDecimal.ZERO;

    public Account(String ownerLogin, AccountType type, Currency currency) {
        this.ownerLogin = ownerLogin;
        this.type = type;
        this.currency = currency;
    }

    public String getId() {
        return id;
    }

    public String getOwnerLogin() {
        return ownerLogin;
    }

    public AccountType getType() {
        return type;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
