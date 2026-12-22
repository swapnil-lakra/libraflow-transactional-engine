package com.libraflow.libraflow_transactional_engine.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.libraflow.libraflow_transactional_engine.entity.Author;
import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.exception.ResourceNotFoundException;
import com.libraflow.libraflow_transactional_engine.repository.AuthorRepository;
import com.libraflow.libraflow_transactional_engine.repository.BookRepository;


@Service
public class BookService {
    
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(
        BookRepository bookRepository,
        AuthorRepository authorRepository
    ){
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional
    public Book createBook(
        Long authorId, String title,
        String isbn, int totalCopies
    ){
        Author author = authorRepository.findById(authorId)
           .orElseThrow(() -> 
           new ResourceNotFoundException(
            "Author not found: " + authorId));

        Book book = new Book(title, isbn, totalCopies);
        author.addBook(book);
        return bookRepository.save(book); 
    }

    @Transactional
    public Book updateTotalCopies(
        Long bookId, int newTotalCopies
    ){
        Book book = bookRepository.findById(bookId)
           .orElseThrow(() -> 
        new ResourceNotFoundException(
            "Book not found: " + bookId
        ));

        book.updateTotalCopies(newTotalCopies);
        return book;
    }

    @Transactional(readOnly = true)
    public List<Book> listAvailableBooks(){
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }
}
