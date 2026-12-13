package com.example.springbootsimpletasktracker.service;

import com.example.springbootsimpletasktracker.entity.User;
import com.example.springbootsimpletasktracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    private final TaskService taskService;

    private final PasswordEncoder passwordEncoder;

    public Flux<User> findAll() {
        return userRepository.findAll();
    }


    public Mono<User> findById(String id) {
        return userRepository.findById(id);
    }


    public Mono<User> save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }


    public Mono<User> update(User newUser, String id) {
        return findById(id)
                .flatMap(existingUser -> {
                    if (newUser.getEmail() != null) {
                        existingUser.setEmail(newUser.getEmail());
                    }
                    if (newUser.getUsername() != null) {
                        existingUser.setUsername(newUser.getUsername());
                    }
                    return userRepository.save(existingUser);
                });
    }


    public Mono<Void> deleteById(String id) {
        return taskService.deleteAllByAuthorId(id)
                .then(userRepository.deleteById(id));
    }
}