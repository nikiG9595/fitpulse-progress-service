package com.fitpulse.progress.controller;

import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressResponse;
import com.fitpulse.progress.dto.ProgressUpdateRequest;
import com.fitpulse.progress.service.ProgressRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/progress")
public class ProgressRecordController {

    private final ProgressRecordService progressRecordService;

    public ProgressRecordController(ProgressRecordService progressRecordService) {
        this.progressRecordService = progressRecordService;
    }

    @PostMapping
    public ResponseEntity<ProgressResponse> create(@Valid @RequestBody ProgressCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(progressRecordService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgressResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProgressUpdateRequest request
    ) {
        return ResponseEntity.ok(progressRecordService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        progressRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProgressResponse>> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(progressRecordService.getByUserId(userId));
    }
}
