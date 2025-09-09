package com.example.reactiveapi.repository;

import com.example.reactiveapi.model.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {

    Mono<User> findByUsername(String username);

    Mono<User> findByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    @Query("SELECT u.*, r.name as role_name FROM users u " +
            "LEFT JOIN roles r ON u.role_id = r.id " +
            "WHERE u.username = :username")
    Mono<User> findByUsernameWithRole(String username);
}