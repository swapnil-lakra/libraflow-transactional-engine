package com.libraflow.libraflow_transactional_engine.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.libraflow.libraflow_transactional_engine.entity.Author;
import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.entity.LoanRecord;
import com.libraflow.libraflow_transactional_engine.entity.LoanStatus;
import com.libraflow.libraflow_transactional_engine.entity.Member;
import com.libraflow.libraflow_transactional_engine.exception.BookNotAvailableException;
import com.libraflow.libraflow_transactional_engine.exception.InactiveMemberException;
import com.libraflow.libraflow_transactional_engine.repository.AuthorRepository;
import com.libraflow.libraflow_transactional_engine.repository.BookRepository;
import com.libraflow.libraflow_transactional_engine.repository.LoanRecordRepository;
import com.libraflow.libraflow_transactional_engine.repository.MemberRepository;

import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
public class LoanServiceTransactionTest {
    
    @Autowired
    private LoanService loanService;
    
    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRecordRepository loanRecordRepository;

    @Test
    void borrowAndReturnUpdatesInventoryAtomically(){
        Author author = authorRepository.save(
            new Author("Martin Kleppmann", "UK")
        );
        Book bookDetails = new Book(
            "Designing Data-Intensive Applications",
            "978-1449373320",
            1);
            
        author.addBook(bookDetails);
        Book book = bookRepository.save(bookDetails);

        Member member = memberRepository.save(
            new Member("Aarav", "aarav@libraflow.dev", true)
        );

         LoanRecord loan = loanService.borrowBook(member.getId(), book.getId());
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isZero();

        assertThatThrownBy(() -> loanService.borrowBook(member.getId(), book.getId()))
                .isInstanceOf(BookNotAvailableException.class);

        LoanRecord returned = loanService.returnBook(loan.getId());
        assertThat(returned.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isEqualTo(1);
        assertThat(loanRecordRepository.findById(loan.getId())).isPresent();
    }

    @Test
    void inactiveMemberCannotBorrow(){
        Author author = authorRepository.save(
            new Author("Kyle Simpson", "US")
        );
        Book bookDetails = new Book(
            "You Don't Know JS",
            "978-1491904244",
            2);
        author.addBook(bookDetails);
        Book book = bookRepository.save(bookDetails);

        Member inactive = memberRepository.save(
            new Member("Riya", "riya@libraflow.dev", false)
        );

        assertThatThrownBy(() -> 
            loanService.borrowBook(inactive.getId(), book.getId()))
            .isInstanceOf(InactiveMemberException.class);
        assertThat(bookRepository.findById(book.getId())
            .orElseThrow().getAvailableCopies()).isEqualTo(2);   
    }

    @Test
    void borrowAndReturnRestoresInventoryAndSetsStatus() {
        Author author = authorRepository.save(new Author("Martin Kleppmann", "UK"));
        Book book = new Book("Designing Data-Intensive Applications", "978-1449373320", 1);
        author.addBook(book);
        book = bookRepository.save(book);
    
        Member member = memberRepository.save(new Member("Aarav", "aarav@libraflow.dev", true));
    
        LoanRecord loan = loanService.borrowBook(member.getId(), book.getId());
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isZero();
    
        LoanRecord returned = loanService.returnBook(loan.getId());
        assertThat(returned.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(returned.getReturnedAt()).isNotNull();
        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isEqualTo(1);
    }
    
    @Test
    void duplicateReturnThrowsIllegalState() {
        Author author = authorRepository.save(new Author("Martin Kleppmann", "UK"));
        Book book = new Book("DDIA", "978-1449373321", 1);
        author.addBook(book);
        book = bookRepository.save(book);
    
        Member member = memberRepository.save(new Member("Aarav", "aarav2@libraflow.dev", true));
        LoanRecord loan = loanService.borrowBook(member.getId(), book.getId());
    
        loanService.returnBook(loan.getId());
    
        assertThatThrownBy(() -> loanService.returnBook(loan.getId()))
            .isInstanceOf(IllegalStateException.class);
    }

}
