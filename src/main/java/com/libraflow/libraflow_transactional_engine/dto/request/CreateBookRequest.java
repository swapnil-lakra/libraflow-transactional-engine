package com.libraflow.libraflow_transactional_engine.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateBookRequest(
    @NotNull @Positive Long authorId,
    @NotNull @Size(max = 180) String title,
    @NotBlank @Size(max = 32) String isbn,
    @Min(0) int totalCopies
){}