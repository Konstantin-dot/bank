package com.example.bank.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final String id = UUID.randomUUID().toString();
    private final String accountId;
    private final LocalDateTime occurredAt = LocalDateTime.now();
    private final BigDecimal amount; // знак: +входящие, -исходящие
    private final TxType type;
    private final String description;

    public Transaction(String accountId, BigDecimal amount, TxType type, String description) {
        this.accountId = accountId;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }
    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TxType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

}
