package com.libraflow.libraflow_transactional_engine.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BorrowBookRequest(
    @NotNull @Positive Long memberId,
    @NotNull @Positive Long bookId
){}