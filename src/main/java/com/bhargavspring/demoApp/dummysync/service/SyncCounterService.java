package com.bhargavspring.demoApp.dummysync.service;

import com.bhargavspring.demoApp.dummysync.entity.SyncCounter;
import com.bhargavspring.demoApp.dummysync.repository.SyncCounterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Allocates a durable ID and returns it again when the same Temporal run retries. */
@Service
public class SyncCounterService {
    private static final long COUNTER_ROW_ID = 1L;
    private final SyncCounterRepository repository;

    public SyncCounterService(SyncCounterRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public int allocateId(String temporalRunId) {
        SyncCounter counter = repository.findById(COUNTER_ROW_ID)
                .orElseGet(() -> new SyncCounter(COUNTER_ROW_ID, 1L, null));

        // If the activity committed but its reply was lost, a retry reuses next_id - 1.
        if (temporalRunId.equals(counter.getLastRunId())) {
            return Math.toIntExact(counter.getNextId() - 1);
        }

        long allocatedId = counter.getNextId();
        counter.setNextId(allocatedId + 1);
        counter.setLastRunId(temporalRunId);
        repository.save(counter);
        return Math.toIntExact(allocatedId);
    }
}
