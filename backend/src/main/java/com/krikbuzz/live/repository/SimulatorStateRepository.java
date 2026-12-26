package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.SimulatorState;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SimulatorStateRepository extends JpaRepository<SimulatorState, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SimulatorState s WHERE s.id = 1")
    Optional<SimulatorState> findSingletonForUpdate();
}
