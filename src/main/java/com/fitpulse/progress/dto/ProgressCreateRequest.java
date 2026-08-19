package com.fitpulse.progress.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ProgressCreateRequest(
        @NotNull UUID userId,
        @NotNull @DecimalMin("20.0") @DecimalMax("400.0") BigDecimal weight,
        @DecimalMin("1.0") @DecimalMax("80.0") BigDecimal bodyFatPercentage,
        @NotNull @PastOrPresent LocalDate recordedAt,
        @Size(max = 500) String note
) {
}
