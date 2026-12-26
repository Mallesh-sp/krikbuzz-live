package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<MatchEntity, Long> {
    Optional<MatchEntity> findByPublicId(String publicId);
}
