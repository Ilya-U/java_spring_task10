package com.example.springbootsimpletasktracker.service;

import com.example.springbootsimpletasktracker.entity.Task;
import com.example.springbootsimpletasktracker.entity.TaskStatus;
import com.example.springbootsimpletasktracker.entity.User;
import com.example.springbootsimpletasktracker.repository.TaskRepository;
import com.example.springbootsimpletasktracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;

    private final UserRepository userRepository;

    public Flux<Task> findAll() {
        return mapData(taskRepository.findAll());
    }
    public Mono<Task> findById(String id) {
        return taskRepository.findById(id).flatMap(this::mapData);
    }

    public Mono<Task> save(Task task, String authorId) {
        return userRepository.findById(authorId)
                .flatMap(author -> {
                    var nowDate = Instant.now();
                    task.setAuthorId(authorId);
                    task.setAssigneeId(task.getAssigneeId());
                    task.addObserver(authorId);
                    task.setCreatedAt(nowDate);
                    task.setUpdatedAt(nowDate);
                    task.setStatus(task.getStatus() == null ? TaskStatus.TODO : task.getStatus());

                    return taskRepository.save(task);
                });
    }

    public Mono<Task> update(Task newTask, String id) {
        return taskRepository.findById(id)
                .flatMap(it -> {
                    if (StringUtils.hasText(newTask.getName())) {
                        it.setName(newTask.getName());
                    }
                    if (StringUtils.hasText(newTask.getDescription())) {
                        it.setDescription(newTask.getDescription());
                    }
                    if (StringUtils.hasText(newTask.getAuthorId())) {
                        it.setAuthorId(newTask.getAuthorId());
                    }
                    if (StringUtils.hasText(newTask.getAssigneeId())) {
                        it.setAssigneeId(newTask.getAssigneeId());
                    }
                    if (newTask.getStatus() != null) {
                        it.setStatus(newTask.getStatus());
                    }
                    it.setUpdatedAt(Instant.now());

                    return taskRepository.save(it);
                });
    }

    public Mono<Task> addObserver(String taskId, String userId) {
        return taskRepository.findById(taskId)
                .flatMap(it -> {
                    it.setUpdatedAt(Instant.now());
                    it.addObserver(userId);

                    return taskRepository.save(it);
                });
    }

    public Mono<Void> deleteById(String id) {
        return taskRepository.deleteById(id);
    }

    public Mono<Void> deleteAllByAuthorId(String authorId) {
        return taskRepository.deleteAllByAuthorId(authorId);
    }

    private Flux<Task> mapData(Flux<Task> tasks) {
        return tasks.flatMap(this::mapData);
    }

    private Mono<Task> mapData(Task task) {
        Mono<User> authorMono = task.getAuthorId() != null ? userRepository.findById(task.getAuthorId()) : Mono.empty();
        Mono<User> assigneeMono = task.getAssigneeId() != null ? userRepository.findById(task.getAssigneeId()) : Mono.empty();
        Flux<User> observersFlux = Flux.fromIterable(task.getObserverIds())
                .flatMap(userRepository::findById);

        return Mono.zip(authorMono.defaultIfEmpty(User.EMPTY), assigneeMono.defaultIfEmpty(User.EMPTY),
                        observersFlux.collectList())
                .map(t -> {
                    User author = t.getT1();
                    User assignee = t.getT2();
                    List<User> observers = t.getT3();

                    if (author != User.EMPTY) {
                        task.setAuthor(author);
                    }
                    if (assignee != User.EMPTY) {
                        task.setAssignee(assignee);
                    }
                    task.setObservers(observers);

                    return task;
                });
    }

}
