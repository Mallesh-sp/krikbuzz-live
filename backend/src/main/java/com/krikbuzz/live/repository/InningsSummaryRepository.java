package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.InningsSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InningsSummaryRepository extends JpaRepository<InningsSummary, Long> {
    Optional<InningsSummary> findByInningsId(Long inningsId);
    List<InningsSummary> findByMatchIdOrderByIdAsc(Long matchId);
}
