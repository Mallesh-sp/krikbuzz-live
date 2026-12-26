package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Prediction;
import com.krikbuzz.live.model.PredictionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    boolean existsByUserIdAndInningsIdAndOverNumber(Long userId, Long inningsId, int overNumber);

    List<Prediction> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Prediction p WHERE p.inningsId = :inningsId AND p.overNumber = :overNumber AND p.status = :status")
    List<Prediction> findPendingForSettlement(
            @Param("inningsId") Long inningsId,
            @Param("overNumber") int overNumber,
            @Param("status") PredictionStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Prediction p WHERE p.inningsId = :inningsId AND p.status = :status")
    List<Prediction> findAllPendingInInningsForVoid(
            @Param("inningsId") Long inningsId,
            @Param("status") PredictionStatus status
    );
}
