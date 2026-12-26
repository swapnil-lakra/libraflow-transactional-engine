package com.libraflow.libraflow_transactional_engine.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.libraflow.libraflow_transactional_engine.entity.Author;
import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.repository.AuthorRepository;
import com.libraflow.libraflow_transactional_engine.repository.BookRepository;

@SpringBootTest
public class BookOptimisticLockingTest {
    
    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

     @Test
    void concurrentStaleBookUpdateThrowsOptimisticLockingFailure() {
        TransactionTemplate requiresNew = new TransactionTemplate(transactionManager);
        requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        Long bookId = requiresNew.execute(status -> {
            Author author = authorRepository.save(new Author("Martin Kleppmann", "UK"));
            Book book = new Book("Designing Data-Intensive Applications", "978-1449373320", 2);
            author.addBook(book);
            return bookRepository.save(book).getId();
        });

        Book staleCopy = requiresNew.execute(status ->
            bookRepository.findById(bookId).orElseThrow()
        );

        requiresNew.executeWithoutResult(status -> {
            Book latest = bookRepository.findById(bookId).orElseThrow();
            latest.decrementAvailableCopies();
            bookRepository.saveAndFlush(latest);
        });

        staleCopy.decrementAvailableCopies();

        assertThatThrownBy(() ->
            requiresNew.executeWithoutResult(status -> bookRepository.saveAndFlush(staleCopy))
        ).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Book persisted = bookRepository.findById(bookId).orElseThrow();
        assertThat(persisted.getAvailableCopies()).isEqualTo(1);
    }
}
