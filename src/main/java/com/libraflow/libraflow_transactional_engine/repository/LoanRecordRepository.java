package com.libraflow.libraflow_transactional_engine.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libraflow.libraflow_transactional_engine.entity.LoanRecord;
import com.libraflow.libraflow_transactional_engine.entity.LoanStatus;
import com.libraflow.libraflow_transactional_engine.entity.Member;

public interface LoanRecordRepository 
            extends JpaRepository<LoanRecord, Long>{
    // Derived queries
    List<LoanRecord> findByMemberIdAndReturnedAtIsNull(Member member);

    long countByBookIdAndStatus(Long bookId, LoanStatus status);

    // JPQL aggregation (@Query)
    @Query("""
        SELECT COALESCE(SUM(l.fineAmount),0)
        FROM LoanRecord l
        WHERE l.member.id = :memberId
        AND l.returnedAt IS NULL
    """)
    BigDecimal sumUnpaidFineByMemberId(
        @Param("memberId") Long memberId);

    // Overdue loans with JOIN FETCH to avoid N+1
    @Query(
        """
        SELECT l from LoanRecord l
        JOIN FETCH l.book b
        JOIN FETCH b.author 
        JOIN FETCH l.member m
        WHERE l.status = :status
        AND l.dueDate < :asOfDate
        AND l.returnedAt IS NULL
        """
    )
    List<LoanRecord> findOverdueLoansWithDetails(
        @Param("status") LoanStatus status,
        @Param("asOfDate") LocalDate asOfDate
    );

    // N+1 comparison pair for GET /api/loans:
    // 1) Baseline: inherited findAll() triggers N+1 when DTO maps book & member
    // 2) EntityGraph fix:
    @EntityGraph(attributePaths = {"book", "member"})
    @Query("SELECT l FROM LoanRecord l WHERE l.status = :status")
    List<LoanRecord> findAllByStatusWithGraph(
        @Param("status") LoanStatus status
    );
    
    // 3) Explicit JOIN FETCH fix:
    @Query("""
        SELECT l FROM LoanRecord l
        JOIN FETCH l.book
        JOIN FETCH l.member
        WHERE l.status = :status
    """)
    List<LoanRecord> findAllByStatusJoinFetch(
        @Param("status") LoanStatus status
    );
}
