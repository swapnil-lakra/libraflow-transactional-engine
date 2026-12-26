package com.libraflow.libraflow_transactional_engine.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libraflow.libraflow_transactional_engine.entity.Book;
import java.util.List;


public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    List<Book> findByAvailableCopiesGreaterThan(int count);

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT b from Book b JOIN FETCH b.author WHERE b.id = :id")
    Optional<Book> findByIdWithAuthor(@Param("id") Long id);

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT b from Book b")
    List<Book> findAllWithAuthor();
}
