package com.example.reactiveapi.repository;

import com.example.reactiveapi.model.Role;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface RoleRepository extends R2dbcRepository<Role, Long> {

    Mono<Role> findByName(String name);

    Mono<Boolean> existsByName(String name);
}