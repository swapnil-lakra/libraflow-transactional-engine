package com.libraflow.libraflow_transactional_engine.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.libraflow.libraflow_transactional_engine.entity.LoanStatus;

public record LoanResponse(
    Long loanId,
    Long bookId,
    String bookTitle,
    Long memberId,
    String memberName,
    LocalDateTime borrowedAt,
    LocalDate dueDate,
    LocalDateTime returnedAt,
    BigDecimal fineAmount,
    LoanStatus status
) {
}
