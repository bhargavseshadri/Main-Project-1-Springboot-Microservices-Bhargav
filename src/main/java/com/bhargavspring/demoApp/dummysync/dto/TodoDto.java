package com.bhargavspring.demoApp.dummysync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The JSON fields returned by DummyJSON's /todos/{id} endpoint. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoDto {
    private int id;
    private String todo;
    private boolean completed;
    private int userId;
}
