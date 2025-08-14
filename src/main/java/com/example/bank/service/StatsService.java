package com.example.bank.service;

import com.example.bank.domain.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class StatsService {

    public static class Stats {
        public final BigDecimal income;
        public final BigDecimal expense;
        public Stats(BigDecimal income, BigDecimal expense) {
            this.income = income;
            this.expense = expense;
        }
    }

    public Stats compute(List<Transaction> all, LocalDate from, LocalDate to) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (Transaction t : all) {
            LocalDate d = t.getOccurredAt().toLocalDate();
            if ( (d.isEqual(from) || d.isAfter(from)) && (d.isEqual(to) || d.isBefore(to)) ) {
                if (t.getAmount().signum() >= 0) income = income.add(t.getAmount());
                else expense = expense.add(t.getAmount().abs());
            }
        }
        return new Stats(income, expense);
    }
}
