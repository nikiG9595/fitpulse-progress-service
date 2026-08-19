package com.fitpulse.progress.repository;

import com.fitpulse.progress.model.ProgressRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ProgressRecordRepository extends JpaRepository<ProgressRecord, UUID> {

    List<ProgressRecord> findAllByUserIdOrderByRecordedAtDesc(UUID userId);

    boolean existsByUserIdAndRecordedAt(UUID userId, LocalDate recordedAt);

    boolean existsByUserIdAndRecordedAtAndIdNot(UUID userId, LocalDate recordedAt, UUID id);
}
