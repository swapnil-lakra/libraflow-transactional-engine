package com.libraflow.libraflow_transactional_engine.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libraflow.libraflow_transactional_engine.entity.Member;

public interface  MemberRepository extends JpaRepository<Member, Long>{
    
    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);
}
