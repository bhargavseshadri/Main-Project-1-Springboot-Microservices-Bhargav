package com.bhargavspring.demoApp.dummysync.controller;

import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import com.bhargavspring.demoApp.dummysync.entity.QuoteEntity;
import com.bhargavspring.demoApp.dummysync.entity.TodoEntity;
import com.bhargavspring.demoApp.dummysync.service.DummyJsonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only endpoints for testing the remote API and viewing saved records. */
@RestController
@RequestMapping("/api")
@Tag(name = "DummyJSON data", description = "Fetch remote records and view locally stored records")
public class DummyJsonController {
    private final DummyJsonService service;

    public DummyJsonController(DummyJsonService service) {
        this.service = service;
    }

    @GetMapping("/external/todos/{id}")
    @Operation(summary = "Fetch one todo from DummyJSON without storing it")
    public TodoDto getExternalTodo(@PathVariable int id) {
        return service.fetchTodo(id);
    }

    @GetMapping("/external/quotes/{id}")
    @Operation(summary = "Fetch one quote from DummyJSON without storing it")
    public QuoteDto getExternalQuote(@PathVariable int id) {
        return service.fetchQuote(id);
    }

    @GetMapping("/todos")
    @Operation(summary = "List todos stored in PostgreSQL")
    public List<TodoEntity> getStoredTodos() {
        return service.getStoredTodos();
    }

    @GetMapping("/quotes")
    @Operation(summary = "List quotes stored in PostgreSQL")
    public List<QuoteEntity> getStoredQuotes() {
        return service.getStoredQuotes();
    }
}
