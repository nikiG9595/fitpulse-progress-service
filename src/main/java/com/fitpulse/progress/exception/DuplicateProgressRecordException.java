package com.fitpulse.progress.exception;

import java.time.LocalDate;

public class DuplicateProgressRecordException extends RuntimeException {

    public DuplicateProgressRecordException(LocalDate recordedAt) {
        super("A progress record already exists for " + recordedAt);
    }
}
