package com.bhargavspring.demoApp.dummysync.config;

import com.bhargavspring.demoApp.dummysync.activity.DummyJsonSyncActivitiesImpl;
import com.bhargavspring.demoApp.dummysync.workflow.DummyJsonSyncWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Connects this Spring application to the local Temporal service and starts its worker. */
@Configuration
@ConditionalOnProperty(prefix = "dummyjson.temporal", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TemporalConfiguration {
    @Bean
    WorkflowServiceStubs workflowServiceStubs(@Value("${dummyjson.temporal.address}") String address) {
        return WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder().setTarget(address).build());
    }

    @Bean
    WorkflowClient workflowClient(
            WorkflowServiceStubs service,
            @Value("${dummyjson.temporal.namespace}") String namespace) {
        return WorkflowClient.newInstance(
                service,
                WorkflowClientOptions.newBuilder().setNamespace(namespace).build());
    }

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    WorkerFactory temporalWorkerFactory(
            WorkflowClient client,
            DummyJsonSyncActivitiesImpl activities,
            @Value("${dummyjson.temporal.task-queue}") String taskQueue) {
        WorkerFactory factory = WorkerFactory.newInstance(client);
        Worker worker = factory.newWorker(taskQueue);
        worker.registerWorkflowImplementationTypes(DummyJsonSyncWorkflowImpl.class);
        worker.registerActivitiesImplementations(activities);
        return factory;
    }
}
