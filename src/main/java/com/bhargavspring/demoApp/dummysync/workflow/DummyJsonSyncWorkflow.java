package com.bhargavspring.demoApp.dummysync.workflow;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/** Workflow contract. Temporal uses this annotated interface to identify the workflow type. */
@WorkflowInterface
public interface DummyJsonSyncWorkflow {
    @WorkflowMethod
    int runSync();
}
