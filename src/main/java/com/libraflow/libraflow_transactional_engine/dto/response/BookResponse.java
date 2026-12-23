package com.libraflow.libraflow_transactional_engine.dto.response;

public record BookResponse(
    Long id,
    String title,
    String isbn,
    int totalCopies,
    int availableCopies,
    Long authorId,
    String athorName
) {
}
