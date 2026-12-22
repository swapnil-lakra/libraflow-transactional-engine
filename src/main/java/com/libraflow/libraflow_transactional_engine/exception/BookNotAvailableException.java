package com.libraflow.libraflow_transactional_engine.exception;

public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(String message){
        super(message);
    }
}
