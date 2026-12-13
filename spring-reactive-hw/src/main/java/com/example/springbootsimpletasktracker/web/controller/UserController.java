package com.example.springbootsimpletasktracker.web.controller;

import com.example.springbootsimpletasktracker.entity.RoleType;
import com.example.springbootsimpletasktracker.entity.User;
import com.example.springbootsimpletasktracker.mapper.UserMapper;
import com.example.springbootsimpletasktracker.service.UserService;
import com.example.springbootsimpletasktracker.web.model.request.UpsertUserRequest;
import com.example.springbootsimpletasktracker.web.model.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final UserMapper userMapper;

    @PostMapping
    public Mono<ResponseEntity<UserResponse>> create(@RequestBody UpsertUserRequest request,
                                                     @RequestParam RoleType role) {
        User user = userMapper.requestToUser(request);
        user.addRole(role);

        return userService.save(user)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(userMapper.userToResponse(saved)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Flux<UserResponse> findAll() {
        return userService.findAll()
                .map(userMapper::userToResponse);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<ResponseEntity<UserResponse>> findById(@PathVariable String id) {
        return userService.findById(id)
                .map(found -> ResponseEntity.ok(userMapper.userToResponse(found)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<ResponseEntity<UserResponse>> update(@RequestBody UpsertUserRequest request,
                                                     @PathVariable String id) {
        return userService.update(userMapper.requestToUser(request), id)
                .map(updated -> ResponseEntity.ok(userMapper.userToResponse(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return userService.deleteById(id);
    }
}