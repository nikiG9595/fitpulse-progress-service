package com.fitpulse.progress.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressResponse;
import com.fitpulse.progress.dto.ProgressUpdateRequest;
import com.fitpulse.progress.exception.DuplicateProgressRecordException;
import com.fitpulse.progress.exception.GlobalExceptionHandler;
import com.fitpulse.progress.exception.ProgressRecordNotFoundException;
import com.fitpulse.progress.service.ProgressRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ProgressRecordController.class, GlobalExceptionHandler.class})
class ProgressRecordControllerApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProgressRecordService progressRecordService;

    @Test
    void createShouldReturn201() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();

        ProgressCreateRequest request = new ProgressCreateRequest(
                userId,
                new BigDecimal("80.25"),
                new BigDecimal("17.50"),
                date,
                "Weekly check"
        );

        ProgressResponse response = new ProgressResponse(
                id,
                userId,
                request.weight(),
                request.bodyFatPercentage(),
                date,
                request.note(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(progressRecordService.create(any(ProgressCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/progress")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.weight").value(80.25));
    }

    @Test
    void createShouldReturn400ForInvalidWeight() throws Exception {
        ProgressCreateRequest request = new ProgressCreateRequest(
                UUID.randomUUID(),
                new BigDecimal("5.00"),
                null,
                LocalDate.now(),
                null
        );

        mockMvc.perform(post("/api/progress")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.weight").exists());
    }

    @Test
    void updateShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        ProgressUpdateRequest request = new ProgressUpdateRequest(new BigDecimal("79.50"), null, date, "Updated");
        ProgressResponse response = new ProgressResponse(
                id, userId, request.weight(), null, date, request.note(), LocalDateTime.now(), LocalDateTime.now()
        );
        when(progressRecordService.update(any(UUID.class), any(ProgressUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/progress/{id}", id)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.weight").value(79.5));
    }

    @Test
    void deleteShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/progress/{id}", UUID.randomUUID()))
                .andExpect(status().isNoContent());
    }

    @Test
    void getByUserShouldReturnRecords() throws Exception {
        UUID userId = UUID.randomUUID();
        ProgressResponse response = new ProgressResponse(
                UUID.randomUUID(), userId, new BigDecimal("80.00"), null, LocalDate.now(), null,
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(progressRecordService.getByUserId(userId)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/progress/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(userId.toString()));
    }

    @Test
    void deleteShouldReturn404WhenRecordDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ProgressRecordNotFoundException(id)).when(progressRecordService).delete(id);

        mockMvc.perform(delete("/api/progress/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Progress record with id " + id + " was not found"));
    }

    @Test
    void createShouldReturn409ForDuplicate() throws Exception {
        ProgressCreateRequest request = validCreateRequest();
        when(progressRecordService.create(any())).thenThrow(new DuplicateProgressRecordException(request.recordedAt()));

        mockMvc.perform(post("/api/progress")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateShouldReturn409ForDuplicate() throws Exception {
        UUID id = UUID.randomUUID();
        ProgressUpdateRequest request = new ProgressUpdateRequest(
                new BigDecimal("80.00"), null, LocalDate.now(), null
        );
        when(progressRecordService.update(any(), any())).thenThrow(new DuplicateProgressRecordException(request.recordedAt()));

        mockMvc.perform(put("/api/progress/{id}", id)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A progress record already exists for " + request.recordedAt()));
    }

    @Test
    void createShouldReturn400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/progress")
                        .contentType("application/json")
                        .content("{\"userId\": \"not-a-uuid\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void endpointShouldReturn400ForInvalidPathId() throws Exception {
        mockMvc.perform(delete("/api/progress/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for id"));
    }

    @Test
    void createShouldReturn409ForDatabaseConstraintViolation() throws Exception {
        ProgressCreateRequest request = validCreateRequest();
        when(progressRecordService.create(any())).thenThrow(new DataIntegrityViolationException("constraint"));

        mockMvc.perform(post("/api/progress")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The request conflicts with existing progress data"));
    }

    private ProgressCreateRequest validCreateRequest() {
        return new ProgressCreateRequest(
                UUID.randomUUID(), new BigDecimal("80.00"), null, LocalDate.now(), null
        );
    }
}
