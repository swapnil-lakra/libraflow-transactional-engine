package com.libraflow.libraflow_transactional_engine.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.entity.LoanRecord;
import com.libraflow.libraflow_transactional_engine.entity.LoanStatus;
import com.libraflow.libraflow_transactional_engine.entity.Member;
import com.libraflow.libraflow_transactional_engine.exception.BookNotAvailableException;
import com.libraflow.libraflow_transactional_engine.exception.InactiveMemberException;
import com.libraflow.libraflow_transactional_engine.exception.ResourceNotFoundException;
import com.libraflow.libraflow_transactional_engine.repository.BookRepository;
import com.libraflow.libraflow_transactional_engine.repository.LoanRecordRepository;
import com.libraflow.libraflow_transactional_engine.repository.MemberRepository;

@Service
public class LoanService {
    
    private static final int DEFAULT_LOAN_DAYS = 14;
    private static final BigDecimal DAILY_FINE_RATE = BigDecimal.valueOf(10);

    private final LoanRecordRepository loanRecordRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LoanService(
        LoanRecordRepository loanRecordRepository,
        BookRepository bookRepository,
        MemberRepository memberRepository
    ){
        this.loanRecordRepository = loanRecordRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public LoanRecord borrowBook(Long memberId, Long bookId){
        Member member = memberRepository.findById(memberId)
           .orElseThrow(() -> 
            new ResourceNotFoundException(
                "Member not found: " + memberId));

        if(!member.isMembershipActive()){
            throw new InactiveMemberException(
                "Member account is inactive: " + memberId);
        }

        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> 
            new ResourceNotFoundException(
                "Book not found: " + bookId));

        if(book.getAvailableCopies() <= 0){
            throw new BookNotAvailableException(
                "No copies available for book: " + bookId
            );
        }

        book.decrementAvailableCopies();

        LocalDateTime now = LocalDateTime.now();
        LocalDate dueDate = now.toLocalDate().plusDays(DEFAULT_LOAN_DAYS);
        LoanRecord loan = new LoanRecord(book, member, now, dueDate);
        return loanRecordRepository.save(loan);
    }

    @Transactional
    public LoanRecord returnBook(Long loanId){
        LoanRecord loan = loanRecordRepository.findById(loanId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Loan not found: " + loanId));
        
        if(loan.getStatus() == LoanStatus.RETURNED){
            throw new IllegalStateException(
                "Loan already returned: " + loanId
            );
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal fine = calculateFine(
            loan.getDueDate(),
            now.toLocalDate());

        loan.markReturned(now, fine);
        loan.getBook().incrementAvailableCopies();

        return loan;
    }

    @Transactional(readOnly = true)
    public List<LoanRecord> findAllActiveLoans(){
        return loanRecordRepository.findAllByStatusJoinFetch(LoanStatus.ACTIVE);
    }

    private BigDecimal calculateFine(LocalDate dueDate, LocalDate returnedDate){
        if(!returnedDate.isAfter(dueDate)){
            return BigDecimal.ZERO;
        }

        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnedDate);
        return DAILY_FINE_RATE.multiply(BigDecimal.valueOf(overdueDays));
    }
}
