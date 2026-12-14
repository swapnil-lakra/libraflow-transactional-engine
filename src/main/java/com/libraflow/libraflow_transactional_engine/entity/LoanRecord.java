package com.libraflow.libraflow_transactional_engine.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "loan_records",
    indexes = {
        @Index(name = "idx_loan_book_id", columnList = "book_id"),
        @Index(name = "idx_loan_member_id", columnList = "member_id"),
        @Index(name = "idx_loan_status", columnList = "status")
    }
)
public class LoanRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "borrowed_at", nullable = false)
    private LocalDateTime borrowedAt;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Column(name = "fine_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal fineAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    protected LoanRecord(){}

    public LoanRecord(Book book, Member member, LocalDateTime borrowedAt, LocalDate dueDate){
        this.book = book;
        this.member = member;
        this.borrowedAt = borrowedAt;
        this.dueDate = dueDate;
        this.fineAmount = BigDecimal.ZERO;
        this.status = LoanStatus.ACTIVE;
    }

    public void markReturned(LocalDateTime returnedTime, BigDecimal calculatedFine){
        this.returnedAt = returnedTime;
        this.fineAmount = calculatedFine != null ? calculatedFine : BigDecimal.ZERO;
        this.status = LoanStatus.RETURNED;
    }

    public Long getId(){
        return id;
    }

    public Book getBook(){
        return book;
    }

    public void setBook(Book book){
        this.book = book;
    }

    public Member getMember(){
        return member;
    }

    public void setMember(Member member){
        this.member = member;
    }

    public LocalDateTime getBorrowedAt(){
        return borrowedAt;
    }

    public LocalDate getDueDate(){
        return dueDate;
    }

    public LocalDateTime getReturnedAt(){
        return returnedAt;
    }

    public BigDecimal getFineAmount(){
        return fineAmount;
    }

    public void setFineAmount(BigDecimal fineAmount){
        this.fineAmount = fineAmount;
    }

    public LoanStatus getStatus(){
        return status;
    }

    public void setStatus(LoanStatus status){
        this.status = status;
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof LoanRecord other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }

    @Override   
    public String toString(){
        return "LoanRecord{id=" + id + ", status=" + status + ", dueDate=" + dueDate + ", fineAmount=" + fineAmount + "}";
    }
}
