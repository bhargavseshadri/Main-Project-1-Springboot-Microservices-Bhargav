package com.bhargavspring.demoApp.dummysync.activity;

import com.bhargavspring.demoApp.dummysync.client.DummyJsonClient;
import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import com.bhargavspring.demoApp.dummysync.service.DummyJsonService;
import com.bhargavspring.demoApp.dummysync.service.MissingExternalRecordException;
import com.bhargavspring.demoApp.dummysync.service.SyncCounterService;
import io.temporal.failure.ApplicationFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Real implementations registered with the Temporal worker. */
@Component
public class DummyJsonSyncActivitiesImpl implements DummyJsonSyncActivities {
    private static final Logger log = LoggerFactory.getLogger(DummyJsonSyncActivitiesImpl.class);

    private final SyncCounterService counterService;
    private final DummyJsonClient client;
    private final DummyJsonService syncService;

    public DummyJsonSyncActivitiesImpl(
            SyncCounterService counterService,
            DummyJsonClient client,
            DummyJsonService syncService) {
        this.counterService = counterService;
        this.client = client;
        this.syncService = syncService;
    }

    @Override
    public int allocateId(String temporalRunId) {
        int id = counterService.allocateId(temporalRunId);
        log.info("Allocated DummyJSON ID {} for Temporal run {}", id, temporalRunId);
        return id;
    }

    @Override
    public TodoDto fetchTodo(int id) {
        try {
            return client.getTodo(id);
        } catch (MissingExternalRecordException exception) {
            // A 404 will stay a 404, so tell Temporal not to retry this activity.
            throw ApplicationFailure.newNonRetryableFailure(exception.getMessage(), "RecordNotFound");
        }
    }

    @Override
    public QuoteDto fetchQuote(int id) {
        try {
            return client.getQuote(id);
        } catch (MissingExternalRecordException exception) {
            throw ApplicationFailure.newNonRetryableFailure(exception.getMessage(), "RecordNotFound");
        }
    }

    @Override
    public void saveRecords(TodoDto todo, QuoteDto quote) {
        syncService.saveSyncRecords(todo, quote);
        log.info("Saved todo and quote records using ID {}", todo.getId());
    }
}
