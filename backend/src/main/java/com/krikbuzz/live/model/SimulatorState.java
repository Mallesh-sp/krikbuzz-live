package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "simulator_state")
public class SimulatorState {

    @Id
    private Integer id = 1;

    @Column(name = "current_match_id")
    private Long currentMatchId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SimulatorStatus status = SimulatorStatus.STOPPED;

    @Column(name = "tick_interval_ms", nullable = false)
    private int tickIntervalMs = 2500;

    @Column(name = "next_sequence_number", nullable = false)
    private long nextSequenceNumber = 1L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SimulatorPhase phase = SimulatorPhase.IDLE;

    @Column(name = "phase_until")
    private Instant phaseUntil;

    @Column(name = "lock_owner", length = 100)
    private String lockOwner;

    @Column(name = "lock_expires_at")
    private Instant lockExpiresAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public Integer getId() { return id; }
    public Long getCurrentMatchId() { return currentMatchId; }
    public SimulatorStatus getStatus() { return status; }
    public int getTickIntervalMs() { return tickIntervalMs; }
    public long getNextSequenceNumber() { return nextSequenceNumber; }
    public SimulatorPhase getPhase() { return phase; }
    public Instant getPhaseUntil() { return phaseUntil; }
    public String getLockOwner() { return lockOwner; }
    public Instant getLockExpiresAt() { return lockExpiresAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setCurrentMatchId(Long currentMatchId) { this.currentMatchId = currentMatchId; }
    public void setStatus(SimulatorStatus status) { this.status = status; }
    public void setTickIntervalMs(int tickIntervalMs) { this.tickIntervalMs = tickIntervalMs; }
    public void setNextSequenceNumber(long nextSequenceNumber) { this.nextSequenceNumber = nextSequenceNumber; }
    public void setPhase(SimulatorPhase phase) { this.phase = phase; }
    public void setPhaseUntil(Instant phaseUntil) { this.phaseUntil = phaseUntil; }
    public void setLockOwner(String lockOwner) { this.lockOwner = lockOwner; }
    public void setLockExpiresAt(Instant lockExpiresAt) { this.lockExpiresAt = lockExpiresAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
