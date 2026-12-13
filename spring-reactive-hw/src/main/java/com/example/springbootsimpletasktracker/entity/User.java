package com.example.springbootsimpletasktracker.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashSet;
import java.util.Set;

/**
 * Пользователь трекера задач.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user")
public class User {


    public static final User EMPTY = new User();

    @Id
    @Indexed
    private String id;

    private String username;

    private String email;

    private String password;

    @Field("roles")
    private Set<RoleType> roles = new HashSet<>();

    public void addRole(RoleType role) {
        roles.add(role);
    }
}