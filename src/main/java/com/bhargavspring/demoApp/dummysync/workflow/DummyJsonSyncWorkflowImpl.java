package com.bhargavspring.demoApp.dummysync.workflow;

import com.bhargavspring.demoApp.dummysync.activity.DummyJsonSyncActivities;
import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;

/** Orchestrates the sync using activity calls; it contains no HTTP or database code. */
public class DummyJsonSyncWorkflowImpl implements DummyJsonSyncWorkflow {
    private final DummyJsonSyncActivities activities = Workflow.newActivityStub(
            DummyJsonSyncActivities.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofSeconds(30))
                    .setRetryOptions(RetryOptions.newBuilder()
                            .setInitialInterval(Duration.ofSeconds(2))
                            .setMaximumInterval(Duration.ofSeconds(10))
                            .setMaximumAttempts(3)
                            .setDoNotRetry("RecordNotFound")
                            .build())
                    .build());

    @Override
    public int runSync() {
        // The run ID stays the same when an activity is retried, making allocation idempotent.
        String temporalRunId = Workflow.getInfo().getRunId();
        int id = activities.allocateId(temporalRunId);
        TodoDto todo = activities.fetchTodo(id);
        QuoteDto quote = activities.fetchQuote(id);
        activities.saveRecords(todo, quote);
        return id;
    }
}
