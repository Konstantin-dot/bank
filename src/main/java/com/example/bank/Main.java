package com.example.bank;

import com.example.bank.domain.*;
import com.example.bank.service.*;
import com.example.bank.store.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class Main {

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        // Stores & services
        UserStore userStore = new UserStore();
        AccountStore accountStore = new AccountStore();
        TransactionStore txStore = new TransactionStore();
        AuthService auth = new AuthService(userStore);
        AccountService accounts = new AccountService(accountStore, txStore);
        ExchangeRateService fx = initFxService();
        StatsService statsService = new StatsService();

        System.out.println("Личный кабинет банка");

        // Авторизация
        User current = null;
        while (current == null) {
            System.out.print("Логин: ");
            String login = in.nextLine().trim();
            System.out.print("Пароль: ");
            String pass = in.nextLine().trim();
            current = auth.login(login, pass).orElse(null);
            if (current == null) System.out.println("Неверный логин или пароль. Попробуйте снова.");
        }

        System.out.println("Здравствуйте, " + current.getLogin() + " (" + current.getRole() + ")");

        // Меню по роли
        if (current.getRole() == Role.ADMIN) adminMenu(current, accounts, accountStore, txStore, fx, statsService);
        else userMenu(current, accounts, accountStore, txStore, fx, statsService);

        System.out.println("До свидания!");
    }

    static ExchangeRateService initFxService() {
        try {
            // Попробуем боевой HTTP сервис, если не получится — используем мок
            return new HttpExchangeRateService();
        } catch (Exception e) {
            return new MockExchangeRateService();
        }
    }

    // USER MENU
    private static void userMenu(User current, AccountService accounts, AccountStore accountStore,
                                 TransactionStore txStore, ExchangeRateService fx, StatsService statsService) {
        while (true) {
            System.out.println("\n1. Просмотр счетов");
            System.out.println("2. История (последние 10) для счета");
            System.out.println("3. Пополнить");
            System.out.println("4. Списать");
            System.out.println("5. Перевод другому клиенту");
            System.out.println("6. Курс валют");
            System.out.println("7. Статистика за период");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");
            String c = in.nextLine().trim();
            try {
                switch (c) {
                    case "1" -> showMyAccounts(current, accounts);
                    case "2" -> showLast10(accounts);
                    case "3" -> deposit(accounts);
                    case "4" -> withdraw(accounts);
                    case "5" -> transfer(accounts, accountStore);
                    case "6" -> showFx(fx);
                    case "7" -> showStats(statsService, accounts, txStore, current);
                    case "0" -> {return;}

                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    // ADMIN MENU (плюс просмотр всех счетов/балансов системы)
    private static void adminMenu(User current, AccountService accounts, AccountStore accountStore,
                                  TransactionStore txStore, ExchangeRateService fx, StatsService statsService) {
        while (true) {
            System.out.println("\n[ADMIN]");
            System.out.println("1. Все счета системы");
            System.out.println("2. Общий баланс системы");
            System.out.println("3. Курсы валют");
            System.out.println("4. Войти как обычный пользователь (свои счета)");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");
            String c = in.nextLine().trim();
            try {
                switch (c) {
                    case "1" -> {
                        for (Account a : accountStore.all()) {
                            System.out.printf("ID=%s | owner=%s | %s | %s | баланс=%s%n",
                                    a.getId(), a.getOwnerLogin(), a.getType(), a.getCurrency(), a.getBalance());
                        }
                    }
                    case "2" -> {
                        // суммируем только RUB
                        var sum = accountStore.all().stream()
                                .filter(a -> a.getCurrency().getCurrencyCode().equals("RUB"))
                                .map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
                        System.out.println("Суммарный баланс (RUB): " + sum);
                    }
                    case "3" -> showFx(fx);
                    case "4" -> userMenu(current, accounts, accountStore, txStore, fx, statsService);
                    case "0" -> {
                        return;
                    }

                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    // helper actions
    private static void showMyAccounts(User current, AccountService accounts) {
        var list = accounts.myAccounts(current.getLogin());
        if (list.isEmpty()) { System.out.println("Счетов нет.");
            return;
        }

        for (Account a : list) {
            System.out.printf("ID=%s | %s | %s | баланс=%s%n",
                    a.getId(), a.getType(), a.getCurrency(), a.getBalance());
        }
    }

    private static void showLast10(AccountService accounts) {
        System.out.print("ID счета: ");
        String id = in.nextLine().trim();
        var txs = accounts.lastTransactions(id, 10);
        if (txs.isEmpty()) { System.out.println("Транзакций нет.");
            return;
        }

        txs.forEach(t ->
                System.out.printf("%s | %s | %s | %s%n",
                        t.getOccurredAt(), t.getType(), t.getAmount(), t.getDescription()));
    }

    private static void deposit(AccountService accounts) {
        System.out.print("ID счета: ");
        String id = in.nextLine().trim();
        System.out.print("Сумма пополнения: ");
        BigDecimal amt = new BigDecimal(in.nextLine().trim());
        accounts.deposit(id, amt, "Пополнение");
        System.out.println("Пополнено.");
    }

    private static void withdraw(AccountService accounts) {
        System.out.print("ID счета: ");
        String id = in.nextLine().trim();
        System.out.print("Сумма списания: ");
        BigDecimal amt = new BigDecimal(in.nextLine().trim());
        accounts.withdraw(id, amt, "Списание");
        System.out.println("Списано.");
    }

    private static void transfer(AccountService accounts, AccountStore accountStore) {
        System.out.print("ID вашего (источника) счета: ");
        String fromId = in.nextLine().trim();
        System.out.print("Логин получателя: ");
        String toLogin = in.nextLine().trim();
        System.out.print("Сумма перевода: ");
        BigDecimal amt = new BigDecimal(in.nextLine().trim());
        accounts.transfer(fromId, toLogin, amt, accountStore);
        System.out.println("Перевод выполнен.");
    }

    private static void showFx(ExchangeRateService fx) {
        System.out.print("Базовая валюта (напр. RUB, USD): ");
        String base = in.nextLine().trim().toUpperCase(Locale.ROOT);
        try {
            var rates = fx.latest(base);
            System.out.println("Курсы для " + base + ":");
            rates.entrySet().stream().limit(10).forEach(e ->
                    System.out.printf("%s = %s%n", e.getKey(), e.getValue()));
            if (rates.size() > 10) System.out.println("... (обрезано до 10)");
        } catch (IOException | InterruptedException e) {
            System.out.println("Не удалось получить курсы: " + e.getMessage());
        }
    }

    private static void showStats(StatsService statsService, AccountService accounts,
                                  TransactionStore txStore, User current) {
        var my = accounts.myAccounts(current.getLogin());
        if (my.isEmpty()) { System.out.println("Счетов нет.");
            return;
        }

        System.out.print("ID счета: ");
        String id = in.nextLine().trim();
        var acc = my.stream().filter(a -> a.getId().equals(id)).findFirst();
        if (acc.isEmpty()) { System.out.println("Счет не найден у текущего пользователя.");
            return;
        }

        System.out.print("Дата от (YYYY-MM-DD): ");
        LocalDate from = LocalDate.parse(in.nextLine().trim());
        System.out.print("Дата до (YYYY-MM-DD): ");
        LocalDate to = LocalDate.parse(in.nextLine().trim());

        var all = txStore.allFor(id);
        var s = statsService.compute(all, from, to);
        System.out.println("Доходы:  " + s.income);
        System.out.println("Расходы: " + s.expense);
    }
}
