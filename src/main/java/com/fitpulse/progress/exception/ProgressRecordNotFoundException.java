package com.fitpulse.progress.exception;

import java.util.UUID;

public class ProgressRecordNotFoundException extends RuntimeException {

    public ProgressRecordNotFoundException(UUID id) {
        super("Progress record with id " + id + " was not found");
    }
}
