package com.libraflow.libraflow_transactional_engine.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libraflow.libraflow_transactional_engine.dto.request.CreateBookRequest;
import com.libraflow.libraflow_transactional_engine.dto.request.UpdateBookCopiesRequest;
import com.libraflow.libraflow_transactional_engine.dto.response.BookResponse;
import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.service.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService){
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
        @Valid @RequestBody CreateBookRequest request
    ){
        Book saved = bookService.createBook(
            request.authorId(),
            request.title(),
            request.isbn(),
            request.totalCopies());

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(toResponse(saved));
    }

    @PatchMapping("/{bookId}/copies")
    public BookResponse updateCopies(
        @PathVariable Long bookId,
        @Valid @RequestBody UpdateBookCopiesRequest request
    ){
        Book updated = bookService.updateTotalCopies(bookId, request.totalCopies());
        return toResponse(updated);
    }

    @GetMapping("/available")
    public List<BookResponse> listAvailable(){
        return bookService.listAvailableBooks().stream()
               .map(this::toResponse)
               .toList();
    }

    private BookResponse toResponse(Book book){
        return new BookResponse(
            book.getId(),
            book.getTitle(),
            book.getIsbn(),
            book.getTotalCopies(),
            book.getAvailableCopies(),
            book.getAuthor().getId(),
            book.getAuthor().getName()
        );
    }
}
