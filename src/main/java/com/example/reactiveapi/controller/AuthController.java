package com.example.reactiveapi.controller;

import com.example.reactiveapi.dto.AuthRequest;
import com.example.reactiveapi.dto.AuthResponse;
import com.example.reactiveapi.dto.UserDto;
import com.example.reactiveapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Mono<ResponseEntity<AuthResponse>> login(@Valid @RequestBody AuthRequest authRequest) {
        return authService.authenticate(authRequest)
                .map(authResponse -> ResponseEntity.ok(authResponse))
                .onErrorReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<AuthResponse>> register(@Valid @RequestBody UserDto userDto) {
        return authService.register(userDto)
                .map(authResponse -> ResponseEntity.status(HttpStatus.CREATED).body(authResponse))
                .onErrorReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
    }
}