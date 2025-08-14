package com.example.bank.store;

import com.example.bank.domain.Role;
import com.example.bank.domain.User;

import java.util.*;

public class UserStore {
    private final Map<String, User> users = new HashMap<>();

    public UserStore() {
        // Предустановленные пользователи
        users.put("user1", new User("user1", "user1", Role.USER));
        users.put("user2", new User("user2", "user2", Role.USER));
        users.put("admin", new User("admin", "admin", Role.ADMIN));
    }

    public Optional<User> find(String login) {
        return Optional.ofNullable(users.get(login));
    }

    public Collection<User> all() {
        return users.values();
    }
}
