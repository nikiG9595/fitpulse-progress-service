package com.fitpulse.progress;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressUpdateRequest;
import com.fitpulse.progress.repository.ProgressRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProgressRecordApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProgressRecordRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateReadUpdateAndDeleteUsingRealApplicationLayers() throws Exception {
        UUID userId = UUID.randomUUID();
        LocalDate firstDate = LocalDate.now().minusDays(1);
        ProgressCreateRequest createRequest = new ProgressCreateRequest(
                userId, new BigDecimal("82.50"), new BigDecimal("18.20"), firstDate, " First "
        );

        String response = mockMvc.perform(post("/api/progress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").value("First"))
                .andReturn().getResponse().getContentAsString();
        UUID id = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        mockMvc.perform(get("/api/progress/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id.toString()));

        ProgressUpdateRequest updateRequest = new ProgressUpdateRequest(
                new BigDecimal("81.75"), new BigDecimal("17.80"), LocalDate.now(), "Updated"
        );
        mockMvc.perform(put("/api/progress/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value(81.75))
                .andExpect(jsonPath("$.note").value("Updated"));

        mockMvc.perform(delete("/api/progress/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/progress/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDuplicateCreateAndDuplicateUpdate() throws Exception {
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        UUID firstId = create(userId, date);
        UUID secondId = create(userId, date.minusDays(1));

        ProgressCreateRequest duplicateCreate = new ProgressCreateRequest(
                userId, new BigDecimal("80.00"), null, date, null
        );
        mockMvc.perform(post("/api/progress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateCreate)))
                .andExpect(status().isConflict());

        ProgressUpdateRequest duplicateUpdate = new ProgressUpdateRequest(
                new BigDecimal("79.00"), null, date, null
        );
        mockMvc.perform(put("/api/progress/{id}", secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUpdate)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/progress/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId.toString()));
    }

    private UUID create(UUID userId, LocalDate date) throws Exception {
        ProgressCreateRequest request = new ProgressCreateRequest(
                userId, new BigDecimal("82.00"), null, date, null
        );
        String response = mockMvc.perform(post("/api/progress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(objectMapper.readTree(response).get("id").asText());
    }
}
