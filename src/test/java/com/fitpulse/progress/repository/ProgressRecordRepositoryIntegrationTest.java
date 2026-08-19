package com.fitpulse.progress.repository;

import com.fitpulse.progress.model.ProgressRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ProgressRecordRepositoryIntegrationTest {

    @Autowired
    private ProgressRecordRepository repository;

    @Test
    void shouldFindRecordsByUserInDescendingDateOrder() {
        UUID userId = UUID.randomUUID();

        repository.save(createRecord(userId, LocalDate.now().minusDays(2), "83.00"));
        repository.save(createRecord(userId, LocalDate.now(), "82.00"));

        List<ProgressRecord> records = repository.findAllByUserIdOrderByRecordedAtDesc(userId);

        assertEquals(2, records.size());
        assertEquals(LocalDate.now(), records.getFirst().getRecordedAt());
        assertTrue(repository.existsByUserIdAndRecordedAt(userId, LocalDate.now()));
    }

    @Test
    void shouldEnforceUniqueUserAndRecordedDate() {
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        repository.saveAndFlush(createRecord(userId, date, "83.00"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(createRecord(userId, date, "82.00"))
        );
    }

    private ProgressRecord createRecord(UUID userId, LocalDate date, String weight) {
        ProgressRecord record = new ProgressRecord();
        record.setUserId(userId);
        record.setRecordedAt(date);
        record.setWeight(new BigDecimal(weight));
        record.markCreated();
        return record;
    }
}
