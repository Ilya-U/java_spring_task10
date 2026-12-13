package com.example.springbootsimpletasktracker.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "task")
@FieldNameConstants
public class Task {

    @Id
    @Indexed
    private String id;

    private String name;

    private String description;

    private Instant createdAt;

    private Instant updatedAt;

    private TaskStatus status;

    private String authorId;

    private String assigneeId;

    private Set<String> observerIds = new HashSet<>();

    @ReadOnlyProperty
    @ToString.Exclude
    private User author;

    @ReadOnlyProperty
    @ToString.Exclude
    private User assignee;

    @ReadOnlyProperty
    @ToString.Exclude
    private List<User> observers = new ArrayList<>();

    public void addObserver(String userId) {
        if (observerIds == null) {
            observerIds = new HashSet<>();
        }
        observerIds.add(userId);
    }
}