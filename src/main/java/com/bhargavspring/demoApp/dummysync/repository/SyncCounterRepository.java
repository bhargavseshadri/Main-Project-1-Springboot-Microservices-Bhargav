package com.bhargavspring.demoApp.dummysync.repository;

import com.bhargavspring.demoApp.dummysync.entity.SyncCounter;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for the single persistent sync counter row (ID 1). */
public interface SyncCounterRepository extends JpaRepository<SyncCounter, Long> {
}
