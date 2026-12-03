package com.bhargavspring.demoApp.dummysync.controller;

import com.bhargavspring.demoApp.dummysync.dto.SyncStartResponse;
import com.bhargavspring.demoApp.dummysync.workflow.DummyJsonSyncWorkflow;
import io.temporal.api.enums.v1.WorkflowIdReusePolicy;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Starts the same workflow used by the recurring schedule when a learner requests a sync. */
@RestController
@RequestMapping("/api/sync")
@Tag(name = "Temporal sync", description = "Start a DummyJSON synchronization workflow")
@ConditionalOnProperty(prefix = "dummyjson.temporal", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SyncController {
    private static final String WORKFLOW_ID = "dummyjson-sync";

    private final WorkflowClient workflowClient;
    private final String taskQueue;

    public SyncController(
            WorkflowClient workflowClient,
            @Value("${dummyjson.temporal.task-queue}") String taskQueue) {
        this.workflowClient = workflowClient;
        this.taskQueue = taskQueue;
    }

    @PostMapping("/start")
    @Operation(summary = "Start a sync workflow now")
    public ResponseEntity<SyncStartResponse> startSync() {
        DummyJsonSyncWorkflow workflow = workflowClient.newWorkflowStub(
                DummyJsonSyncWorkflow.class,
                WorkflowOptions.newBuilder()
                        // The fixed ID prevents manual requests from overlapping the scheduled run.
                        .setWorkflowId(WORKFLOW_ID)
                        .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE)
                        .setTaskQueue(taskQueue)
                        .build());

        try {
            WorkflowStub.fromTyped(workflow).start();
            return ResponseEntity.accepted()
                    .body(new SyncStartResponse(WORKFLOW_ID, "Sync workflow started"));
        } catch (io.temporal.client.WorkflowExecutionAlreadyStarted exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new SyncStartResponse(WORKFLOW_ID, "A sync workflow is already running"));
        }
    }
}
