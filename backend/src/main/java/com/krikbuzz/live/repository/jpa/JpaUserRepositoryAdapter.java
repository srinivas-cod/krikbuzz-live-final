package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.UserRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Primary
public class JpaUserRepositoryAdapter implements UserRepository {
    private final SpringDataUserRepository jpa;

    public JpaUserRepositoryAdapter(SpringDataUserRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public User save(User user) {
        return jpa.save(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return jpa.findByEmailIgnoreCase(email.trim());
    }

    @Override
    public Optional<User> findById(String id) {
        return jpa.findById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null) return false;
        return jpa.existsByEmailIgnoreCase(email.trim());
    }
}
