package com.libraflow.libraflow_transactional_engine.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libraflow.libraflow_transactional_engine.dto.request.BorrowBookRequest;
import com.libraflow.libraflow_transactional_engine.dto.response.LoanResponse;
import com.libraflow.libraflow_transactional_engine.entity.LoanRecord;
import com.libraflow.libraflow_transactional_engine.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    
    private final LoanService loanService;

    public LoanController(LoanService loanService){
        this.loanService = loanService;
    }

    @RequestMapping("/borrow")
    public ResponseEntity<LoanResponse> borrowBook(
        @Valid @RequestBody BorrowBookRequest request
    ){
        LoanRecord loan = loanService.borrowBook(request.memberId(), request.bookId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(loan)); 
    }

    @PostMapping("/{loanId}/return")
    public LoanResponse returnBook(@PathVariable Long loanId){
        LoanRecord loan = loanService.returnBook(loanId);
        return toResponse(loan);
    }

    @GetMapping("/active")
    public List<LoanResponse> getActiveLoans(){
        return loanService.findAllActiveLoans().stream()
               .map(this::toResponse)
               .toList();
    }

    private LoanResponse toResponse(LoanRecord loan){
        return new LoanResponse(
            loan.getId(),   
            loan.getBook().getId(),
            loan.getBook().getTitle(),
            loan.getMember().getId(),
            loan.getMember().getName(),
            loan.getBorrowedAt(),
            loan.getDueDate(),
            loan.getReturnedAt(),
            loan.getFineAmount(),
            loan.getStatus()
        );
    }
}
