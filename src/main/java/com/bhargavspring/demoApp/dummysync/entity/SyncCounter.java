package com.bhargavspring.demoApp.dummysync.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One-row counter that survives application restarts and remembers the last allocation. */
@Entity
@Table(name = "sync_counter")
@Getter
@Setter
@NoArgsConstructor
public class SyncCounter {
    @Id
    private long id;

    @Column(name = "next_id", nullable = false)
    private long nextId;

    @Column(name = "last_run_id")
    private String lastRunId;

    public SyncCounter(long id, long nextId, String lastRunId) {
        this.id = id;
        this.nextId = nextId;
        this.lastRunId = lastRunId;
    }
}
