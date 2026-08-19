package com.fitpulse.progress.service;

import com.fitpulse.progress.dto.ProgressCreateRequest;
import com.fitpulse.progress.dto.ProgressResponse;
import com.fitpulse.progress.dto.ProgressUpdateRequest;
import com.fitpulse.progress.exception.DuplicateProgressRecordException;
import com.fitpulse.progress.exception.ProgressRecordNotFoundException;
import com.fitpulse.progress.model.ProgressRecord;
import com.fitpulse.progress.repository.ProgressRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProgressRecordServiceImplTest {

    private ProgressRecordRepository repository;
    private ProgressRecordService service;

    @BeforeEach
    void setUp() {
        repository = mock(ProgressRecordRepository.class);
        service = new ProgressRecordServiceImpl(repository);
    }

    @Test
    void createShouldSaveProgressRecord() {
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        ProgressCreateRequest request = new ProgressCreateRequest(
                userId,
                new BigDecimal("82.50"),
                new BigDecimal("18.20"),
                date,
                "  First record  "
        );

        when(repository.existsByUserIdAndRecordedAt(userId, date)).thenReturn(false);
        when(repository.save(any(ProgressRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProgressResponse response = service.create(request);

        ArgumentCaptor<ProgressRecord> captor = ArgumentCaptor.forClass(ProgressRecord.class);
        verify(repository).save(captor.capture());

        assertEquals(userId, response.userId());
        assertEquals(new BigDecimal("82.50"), response.weight());
        assertEquals("First record", response.note());
        assertEquals("First record", captor.getValue().getNote());
    }

    @Test
    void createShouldRejectDuplicateDate() {
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        ProgressCreateRequest request = new ProgressCreateRequest(
                userId,
                new BigDecimal("82.50"),
                null,
                date,
                null
        );

        when(repository.existsByUserIdAndRecordedAt(userId, date)).thenReturn(true);

        assertThrows(DuplicateProgressRecordException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void updateShouldSaveChangedProgressRecord() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now().minusDays(1);
        ProgressRecord record = createRecord(userId, LocalDate.now().minusDays(2));
        ProgressUpdateRequest request = new ProgressUpdateRequest(
                new BigDecimal("81.25"), new BigDecimal("17.00"), date, "  Updated  "
        );

        when(repository.findById(id)).thenReturn(Optional.of(record));
        when(repository.existsByUserIdAndRecordedAtAndIdNot(userId, date, id)).thenReturn(false);
        when(repository.save(record)).thenReturn(record);

        ProgressResponse response = service.update(id, request);

        assertEquals(new BigDecimal("81.25"), response.weight());
        assertEquals(date, response.recordedAt());
        assertEquals("Updated", response.note());
        verify(repository).save(record);
    }

    @Test
    void updateShouldRejectDuplicateDateForSameUser() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        ProgressRecord record = createRecord(userId, date.minusDays(1));
        ProgressUpdateRequest request = new ProgressUpdateRequest(new BigDecimal("81.00"), null, date, null);

        when(repository.findById(id)).thenReturn(Optional.of(record));
        when(repository.existsByUserIdAndRecordedAtAndIdNot(userId, date, id)).thenReturn(true);

        assertThrows(DuplicateProgressRecordException.class, () -> service.update(id, request));
        verify(repository, never()).save(any());
    }

    @Test
    void updateShouldThrowWhenRecordDoesNotExist() {
        UUID id = UUID.randomUUID();
        ProgressUpdateRequest request = new ProgressUpdateRequest(
                new BigDecimal("81.00"), null, LocalDate.now(), null
        );
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProgressRecordNotFoundException.class, () -> service.update(id, request));
    }

    @Test
    void deleteShouldDeleteExistingRecord() {
        UUID id = UUID.randomUUID();
        ProgressRecord record = createRecord(UUID.randomUUID(), LocalDate.now());
        when(repository.findById(id)).thenReturn(Optional.of(record));

        service.delete(id);

        verify(repository).delete(record);
    }

    @Test
    void deleteShouldThrowWhenRecordDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProgressRecordNotFoundException.class, () -> service.delete(id));
        verify(repository, never()).delete(any());
    }

    @Test
    void getByUserIdShouldReturnMappedRecords() {
        UUID userId = UUID.randomUUID();
        ProgressRecord record = createRecord(userId, LocalDate.now());
        when(repository.findAllByUserIdOrderByRecordedAtDesc(userId)).thenReturn(List.of(record));

        List<ProgressResponse> responses = service.getByUserId(userId);

        assertEquals(1, responses.size());
        assertEquals(userId, responses.getFirst().userId());
    }

    private ProgressRecord createRecord(UUID userId, LocalDate date) {
        ProgressRecord record = new ProgressRecord();
        record.setUserId(userId);
        record.setWeight(new BigDecimal("82.00"));
        record.setRecordedAt(date);
        record.markCreated();
        return record;
    }
}
