package com.fitpulse.progress.service;

import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressResponse;
import com.fitpulse.progress.dto.ProgressUpdateRequest;
import com.fitpulse.progress.exception.DuplicateProgressRecordException;
import com.fitpulse.progress.exception.ProgressRecordNotFoundException;
import com.fitpulse.progress.model.ProgressRecord;
import com.fitpulse.progress.repository.ProgressRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProgressRecordServiceImpl implements ProgressRecordService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProgressRecordServiceImpl.class);

    private final ProgressRecordRepository progressRecordRepository;

    public ProgressRecordServiceImpl(ProgressRecordRepository progressRecordRepository) {
        this.progressRecordRepository = progressRecordRepository;
    }

    @Override
    @Transactional
    public ProgressResponse create(ProgressCreateRequest request) {
        if (progressRecordRepository.existsByUserIdAndRecordedAt(request.userId(), request.recordedAt())) {
            throw new DuplicateProgressRecordException(request.recordedAt());
        }

        ProgressRecord record = new ProgressRecord();
        record.setUserId(request.userId());
        record.setWeight(request.weight());
        record.setBodyFatPercentage(request.bodyFatPercentage());
        record.setRecordedAt(request.recordedAt());
        record.setNote(normalizeNote(request.note()));
        record.markCreated();

        ProgressRecord saved = progressRecordRepository.save(record);
        LOGGER.info("Created progress record {} for user {}", saved.getId(), saved.getUserId());

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProgressResponse update(UUID id, ProgressUpdateRequest request) {
        ProgressRecord record = progressRecordRepository.findById(id)
                .orElseThrow(() -> new ProgressRecordNotFoundException(id));

        if (progressRecordRepository.existsByUserIdAndRecordedAtAndIdNot(
                record.getUserId(), request.recordedAt(), id)) {
            throw new DuplicateProgressRecordException(request.recordedAt());
        }

        record.setWeight(request.weight());
        record.setBodyFatPercentage(request.bodyFatPercentage());
        record.setRecordedAt(request.recordedAt());
        record.setNote(normalizeNote(request.note()));
        record.markUpdated();

        ProgressRecord saved = progressRecordRepository.save(record);
        LOGGER.info("Updated progress record {} for user {}", saved.getId(), saved.getUserId());

        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        ProgressRecord record = progressRecordRepository.findById(id)
                .orElseThrow(() -> new ProgressRecordNotFoundException(id));

        progressRecordRepository.delete(record);
        LOGGER.info("Deleted progress record {} for user {}", record.getId(), record.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgressResponse> getByUserId(UUID userId) {
        return progressRecordRepository.findAllByUserIdOrderByRecordedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProgressResponse toResponse(ProgressRecord record) {
        return new ProgressResponse(
                record.getId(),
                record.getUserId(),
                record.getWeight(),
                record.getBodyFatPercentage(),
                record.getRecordedAt(),
                record.getNote(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    private String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }

        return note.trim();
    }
}
