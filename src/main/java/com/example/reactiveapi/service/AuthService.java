package com.example.reactiveapi.service;

import com.example.reactiveapi.dto.AuthRequest;
import com.example.reactiveapi.dto.AuthResponse;
import com.example.reactiveapi.dto.UserDto;
import com.example.reactiveapi.exception.InvalidCredentialsException;
import com.example.reactiveapi.model.User;
import com.example.reactiveapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Mono<AuthResponse> authenticate(AuthRequest authRequest) {
        return userRepository.findByUsername(authRequest.getUsername())
                .switchIfEmpty(Mono.error(new InvalidCredentialsException("Invalid username or password")))
                .filter(user -> passwordEncoder.matches(authRequest.getPassword(), user.getPassword()))
                .switchIfEmpty(Mono.error(new InvalidCredentialsException("Invalid username or password")))
                .filter(User::getEnabled)
                .switchIfEmpty(Mono.error(new InvalidCredentialsException("Account is disabled")))
                .flatMap(user ->
                        jwtService.generateToken(user.getUsername())
                                .map(token -> new AuthResponse(token, user.getUsername(), user.getId()))
                );
    }

    public Mono<AuthResponse> register(UserDto userDto) {
        return userService.createUser(userDto)
                .flatMap(createdUser ->
                        jwtService.generateToken(createdUser.getUsername())
                                .map(token -> new AuthResponse(token, createdUser.getUsername(), createdUser.getId()))
                );
    }
}