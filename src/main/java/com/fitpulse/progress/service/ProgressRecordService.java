package com.fitpulse.progress.service;

import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressResponse;
import com.fitpulse.progress.dto.ProgressUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface ProgressRecordService {

    ProgressResponse create(ProgressCreateRequest request);

    ProgressResponse update(UUID id, ProgressUpdateRequest request);

    void delete(UUID id);

    List<ProgressResponse> getByUserId(UUID userId);
}
