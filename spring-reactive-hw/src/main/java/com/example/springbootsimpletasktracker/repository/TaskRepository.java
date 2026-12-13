package com.example.springbootsimpletasktracker.repository;

import com.example.springbootsimpletasktracker.entity.Task;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface TaskRepository extends ReactiveMongoRepository<Task, String> {

    Mono<Void> deleteAllByAuthorId(String authorId);
}