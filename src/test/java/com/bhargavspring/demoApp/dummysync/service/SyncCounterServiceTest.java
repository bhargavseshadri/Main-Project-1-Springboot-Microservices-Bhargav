package com.bhargavspring.demoApp.dummysync.service;

import com.bhargavspring.demoApp.dummysync.entity.SyncCounter;
import com.bhargavspring.demoApp.dummysync.repository.SyncCounterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Uses a test database to check that allocation and retry state are persisted through JPA. */
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:counter-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(SyncCounterService.class)
class SyncCounterServiceTest {
    @Autowired
    private SyncCounterService service;

    @Autowired
    private SyncCounterRepository repository;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void retryReusesAllocatedIdAndNextRunIncrementsIt() {
        assertEquals(1, service.allocateId("temporal-run-1"));
        assertEquals(1, service.allocateId("temporal-run-1"));
        assertEquals(2, service.allocateId("temporal-run-2"));

        SyncCounter savedCounter = repository.findById(1L).orElseThrow();
        assertEquals(3L, savedCounter.getNextId());
        assertEquals("temporal-run-2", savedCounter.getLastRunId());
    }
}
