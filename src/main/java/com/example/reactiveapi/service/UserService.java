package com.example.reactiveapi.service;

import com.example.reactiveapi.dto.UserDto;
import com.example.reactiveapi.exception.UserAlreadyExistsException;
import com.example.reactiveapi.exception.UserNotFoundException;
import com.example.reactiveapi.model.Role;
import com.example.reactiveapi.model.User;
import com.example.reactiveapi.repository.RoleRepository;
import com.example.reactiveapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Flux<UserDto> getAllUsers() {
        return userRepository.findAll()
                .map(this::convertToDto);
    }

    public Mono<UserDto> getUserById(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)))
                .map(this::convertToDto);
    }

    public Mono<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)))
                .map(this::convertToDto);
    }

    public Mono<UserDto> createUser(UserDto userDto) {
        return userRepository.existsByUsername(userDto.getUsername())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new UserAlreadyExistsException("Username already exists: " + userDto.getUsername()));
                    }
                    return userRepository.existsByEmail(userDto.getEmail());
                })
                .flatMap(emailExists -> {
                    if (emailExists) {
                        return Mono.error(new UserAlreadyExistsException("Email already exists: " + userDto.getEmail()));
                    }
                    return roleRepository.findByName("USER");
                })
                .switchIfEmpty(createDefaultRole())
                .flatMap(role -> {
                    User user = new User();
                    user.setUsername(userDto.getUsername());
                    user.setPassword(passwordEncoder.encode(userDto.getPassword()));
                    user.setEmail(userDto.getEmail());
                    user.setRoleId(role.getId());
                    user.setEnabled(true);

                    return userRepository.save(user);
                })
                .map(this::convertToDto);
    }

    public Mono<UserDto> updateUser(Long id, UserDto userDto) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)))
                .flatMap(existingUser -> {
                    if (userDto.getUsername() != null) {
                        existingUser.setUsername(userDto.getUsername());
                    }
                    if (userDto.getEmail() != null) {
                        existingUser.setEmail(userDto.getEmail());
                    }
                    if (userDto.getPassword() != null) {
                        existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
                    }
                    if (userDto.getEnabled() != null) {
                        existingUser.setEnabled(userDto.getEnabled());
                    }

                    return userRepository.save(existingUser);
                })
                .map(this::convertToDto);
    }

    public Mono<Void> deleteUser(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)))
                .flatMap(user -> userRepository.deleteById(id));
    }

    private Mono<Role> createDefaultRole() {
        Role userRole = new Role("USER");
        return roleRepository.save(userRole);
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.getEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        // Note: Password is not included in DTO for security
        return dto;
    }
}