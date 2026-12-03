package com.bhargavspring.demoApp.dummysync.activity;

import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import io.temporal.activity.ActivityInterface;

/** Activities are the boundary where the workflow may safely perform HTTP and database I/O. */
@ActivityInterface
public interface DummyJsonSyncActivities {
    int allocateId(String temporalRunId);
    TodoDto fetchTodo(int id);
    QuoteDto fetchQuote(int id);
    void saveRecords(TodoDto todo, QuoteDto quote);
}
