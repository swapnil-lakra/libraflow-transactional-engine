package com.libraflow.libraflow_transactional_engine.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libraflow.libraflow_transactional_engine.entity.Author;

public interface  AuthorRepository extends JpaRepository<Author, Long>{

    List<Author> findByNameContainingIgnoreCase(String name);
}
