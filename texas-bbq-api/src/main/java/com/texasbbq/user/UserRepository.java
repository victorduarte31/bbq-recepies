package com.texasbbq.user;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, UUID> {

    public Optional<User> findByEmail(String email) {
        return find("LOWER(email) = ?1", email.toLowerCase()).firstResultOptional();
    }

    public boolean existsByEmail(String email) {
        return count("LOWER(email) = ?1", email.toLowerCase()) > 0;
    }
}
