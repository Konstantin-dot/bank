package com.example.bank.service;

import com.example.bank.domain.User;
import com.example.bank.store.UserStore;

import java.util.Optional;

public class AuthService {
    private final UserStore users;

    public AuthService(UserStore users) { this.users = users; }

    public Optional<User> login(String login, String password) {
        return users.find(login).filter(u -> u.getPassword().equals(password));
    }
}
