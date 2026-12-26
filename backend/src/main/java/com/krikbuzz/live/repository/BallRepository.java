package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Ball;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BallRepository extends JpaRepository<Ball, Long> {
    List<Ball> findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(Long matchId, long afterSequence, Pageable pageable);
    List<Ball> findByInningsIdOrderBySequenceNumberAsc(Long inningsId);
    List<Ball> findByInningsIdAndOverNumberOrderBySequenceNumberAsc(Long inningsId, int overNumber);
    List<Ball> findByMatchIdOrderBySequenceNumberAsc(Long matchId);
}
