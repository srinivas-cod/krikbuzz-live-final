package com.krikbuzz.live.repository.impl;

import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUserRepository implements UserRepository {
    private final ConcurrentHashMap<String, User> byId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, User> byEmail = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        byId.put(user.getId(), user);
        byEmail.put(user.getEmail().toLowerCase(), user);
        return user;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(byEmail.get(email.toLowerCase()));
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null) return false;
        return byEmail.containsKey(email.toLowerCase());
    }
}
