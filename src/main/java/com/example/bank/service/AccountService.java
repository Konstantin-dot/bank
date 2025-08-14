package com.example.bank.service;

import com.example.bank.domain.*;
import com.example.bank.store.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class AccountService {
    private final AccountStore accounts;
    private final TransactionStore txs;

    public AccountService(AccountStore accounts, TransactionStore txs) {
        this.accounts = accounts; this.txs = txs;
    }

    public List<Account> myAccounts(String login) { return accounts.findByOwner(login); }

    public Optional<Account> get(String id) { return accounts.findById(id); }

    public void deposit(String accountId, BigDecimal amount, String note) {
        validateAmount(amount);
        Account acc = accounts.findById(accountId).orElseThrow();
        acc.setBalance(acc.getBalance().add(amount));
        txs.add(new Transaction(acc.getId(), amount, TxType.DEPOSIT, note));
    }

    public void withdraw(String accountId, BigDecimal amount, String note) {
        validateAmount(amount);
        Account acc = accounts.findById(accountId).orElseThrow();
        if (acc.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Недостаточно средств");
        acc.setBalance(acc.getBalance().subtract(amount));
        txs.add(new Transaction(acc.getId(), amount.negate(), TxType.WITHDRAW, note));
    }

    public void transfer(String fromId, String toOwnerLogin, BigDecimal amount, AccountStore accountStore) {
        validateAmount(amount);
        Account from = accounts.findById(fromId).orElseThrow();
        Account to = accountStore.findByOwner(toOwnerLogin).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Получатель не найден или нет счетов"));
        if (!from.getCurrency().equals(to.getCurrency()))
            throw new IllegalArgumentException("Разные валюты счетов (упростим и запретим)");
        if (from.getBalance().compareTo(amount) < 0)
            throw new IllegalArgumentException("Недостаточно средств для перевода");

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        txs.add(new Transaction(from.getId(), amount.negate(), TxType.TRANSFER_OUT,
                "Перевод -> " + to.getOwnerLogin()));
        txs.add(new Transaction(to.getId(), amount, TxType.TRANSFER_IN,
                "Перевод от " + from.getOwnerLogin()));
    }

    public List<Transaction> lastTransactions(String accountId, int n) {
        return txs.lastN(accountId, n);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Сумма должна быть > 0");
    }
}
