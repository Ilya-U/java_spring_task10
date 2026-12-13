package com.example.springbootsimpletasktracker.web.controller;

import com.example.springbootsimpletasktracker.mapper.TaskMapper;
import com.example.springbootsimpletasktracker.security.AppUserPrincipal;
import com.example.springbootsimpletasktracker.service.TaskService;
import com.example.springbootsimpletasktracker.web.model.request.UpsertTaskRequest;
import com.example.springbootsimpletasktracker.web.model.response.TaskResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    private final TaskMapper taskMapper;

    @PostMapping
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public Mono<ResponseEntity<TaskResponse>> create(@RequestBody UpsertTaskRequest request,
                                                     @AuthenticationPrincipal AppUserPrincipal principal) {
        return taskService.save(taskMapper.requestToTask(request), principal.getId())
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.taskToResponse(saved)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Flux<TaskResponse> findAll() {
        return taskService.findAll()
                .map(taskMapper::taskToResponse);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<ResponseEntity<TaskResponse>> findById(@PathVariable String id) {
        return taskService.findById(id)
                .map(found -> ResponseEntity.ok(taskMapper.taskToResponse(found)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public Mono<ResponseEntity<TaskResponse>> update(@RequestBody UpsertTaskRequest request,
                                                     @PathVariable String id) {
        return taskService.update(taskMapper.requestToTask(request), id)
                .map(updated -> ResponseEntity.ok(taskMapper.taskToResponse(updated)));
    }

    @PutMapping("/{id}/observer/{observerId}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<ResponseEntity<TaskResponse>> addObserver(@PathVariable String id,
                                                          @PathVariable String observerId) {
        return taskService.addObserver(id, observerId)
                .map(updated -> ResponseEntity.ok(taskMapper.taskToResponse(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return taskService.deleteById(id);
    }
}