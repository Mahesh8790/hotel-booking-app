package com.example.hotelbookingapp.service;

import com.example.hotelbookingapp.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public DatabaseUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String phone) {
        var account = users.findByPhone(phone)
                .filter(user -> user.getRole() != null && user.getPasswordHash() != null)
                .orElseThrow(() -> new UsernameNotFoundException("Account unavailable"));
        return User.withUsername(account.getPhone()).password(account.getPasswordHash())
                .roles(account.getRole().name()).build();
    }
}
