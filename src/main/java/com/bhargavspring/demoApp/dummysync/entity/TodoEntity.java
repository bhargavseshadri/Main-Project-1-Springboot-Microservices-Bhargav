package com.bhargavspring.demoApp.dummysync.entity;

import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** JPA row for a todo; its ID is assigned from the DummyJSON request. */
@Entity
@Table(name = "todos")
@Getter
@Setter
@NoArgsConstructor
public class TodoEntity {
    @Id
    private int id;

    @Column(nullable = false)
    private String todo;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "user_id", nullable = false)
    private int userId;

    public TodoEntity(TodoDto todo) {
        this.id = todo.getId();
        this.todo = todo.getTodo();
        this.completed = todo.isCompleted();
        this.userId = todo.getUserId();
    }
}
