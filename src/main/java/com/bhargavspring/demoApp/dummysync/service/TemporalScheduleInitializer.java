package com.bhargavspring.demoApp.dummysync.service;

import com.bhargavspring.demoApp.dummysync.workflow.DummyJsonSyncWorkflow;
import io.temporal.api.enums.v1.ScheduleOverlapPolicy;
import io.temporal.api.enums.v1.WorkflowIdReusePolicy;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.schedules.Schedule;
import io.temporal.client.schedules.ScheduleActionStartWorkflow;
import io.temporal.client.schedules.ScheduleClient;
import io.temporal.client.schedules.ScheduleClientOptions;
import io.temporal.client.schedules.ScheduleIntervalSpec;
import io.temporal.client.schedules.SchedulePolicy;
import io.temporal.client.schedules.ScheduleOptions;
import io.temporal.client.schedules.ScheduleSpec;
import io.temporal.serviceclient.WorkflowServiceStubs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/** Creates the recurring schedule once when the application starts. */
@Component
@ConditionalOnProperty(prefix = "dummyjson.temporal", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TemporalScheduleInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(TemporalScheduleInitializer.class);
    private static final String WORKFLOW_ID = "dummyjson-sync";

    private final WorkflowServiceStubs service;
    private final String taskQueue;
    private final String scheduleId;
    private final String namespace;

    public TemporalScheduleInitializer(
            WorkflowServiceStubs service,
            @Value("${dummyjson.temporal.task-queue}") String taskQueue,
            @Value("${dummyjson.temporal.schedule-id}") String scheduleId,
            @Value("${dummyjson.temporal.namespace}") String namespace) {
        this.service = service;
        this.taskQueue = taskQueue;
        this.scheduleId = scheduleId;
        this.namespace = namespace;
    }

    @Override
    public void run(ApplicationArguments args) {
        ScheduleClient scheduleClient = ScheduleClient.newInstance(
                service, ScheduleClientOptions.newBuilder().setNamespace(namespace).build());
        boolean exists = scheduleClient.listSchedules()
                .anyMatch(description -> scheduleId.equals(description.getScheduleId()));

        if (exists) {
            log.info("Temporal schedule '{}' already exists; keeping its current settings", scheduleId);
            return;
        }

        Schedule schedule = Schedule.newBuilder()
                .setAction(ScheduleActionStartWorkflow.newBuilder()
                        .setWorkflowType(DummyJsonSyncWorkflow.class)
                        // Share one Workflow ID with the manual endpoint to avoid parallel syncs.
                        .setOptions(WorkflowOptions.newBuilder()
                                .setWorkflowId(WORKFLOW_ID)
                                .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE)
                                .setTaskQueue(taskQueue)
                                .build())
                        .build())
                .setSpec(ScheduleSpec.newBuilder()
                        .setIntervals(List.of(new ScheduleIntervalSpec(Duration.ofMinutes(15))))
                        .build())
                .setPolicy(SchedulePolicy.newBuilder()
                        .setOverlap(ScheduleOverlapPolicy.SCHEDULE_OVERLAP_POLICY_SKIP)
                        .build())
                .build();

        scheduleClient.createSchedule(scheduleId, schedule, ScheduleOptions.newBuilder().build());
        log.info("Created Temporal schedule '{}' to run every 15 minutes with SKIP overlap", scheduleId);
    }
}
