package com.bhargavspring.demoApp.dummysync.service;

import com.bhargavspring.demoApp.dummysync.client.DummyJsonClient;
import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import com.bhargavspring.demoApp.dummysync.entity.QuoteEntity;
import com.bhargavspring.demoApp.dummysync.entity.TodoEntity;
import com.bhargavspring.demoApp.dummysync.repository.QuoteRepository;
import com.bhargavspring.demoApp.dummysync.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Keeps remote lookup, database reads, and database writes out of controllers. */
@Service
public class DummyJsonService {
    private final DummyJsonClient client;
    private final TodoRepository todoRepository;
    private final QuoteRepository quoteRepository;

    public DummyJsonService(DummyJsonClient client, TodoRepository todoRepository, QuoteRepository quoteRepository) {
        this.client = client;
        this.todoRepository = todoRepository;
        this.quoteRepository = quoteRepository;
    }

    public TodoDto fetchTodo(int id) { return client.getTodo(id); }
    public QuoteDto fetchQuote(int id) { return client.getQuote(id); }
    public List<TodoEntity> getStoredTodos() { return todoRepository.findAll(); }
    public List<QuoteEntity> getStoredQuotes() { return quoteRepository.findAll(); }

    /** Saving the same primary keys again updates the rows, so activity retries do not duplicate them. */
    @Transactional
    public void saveSyncRecords(TodoDto todo, QuoteDto quote) {
        todoRepository.save(new TodoEntity(todo));
        quoteRepository.save(new QuoteEntity(quote));
    }
}
