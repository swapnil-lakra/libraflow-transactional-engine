package com.libraflow.libraflow_transactional_engine.dto.request;

import jakarta.validation.constraints.Min;

public record UpdateBookCopiesRequest(
    @Min(0) int totalCopies
) {}
