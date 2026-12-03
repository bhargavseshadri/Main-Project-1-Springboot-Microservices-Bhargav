package com.bhargavspring.demoApp.dummysync.controller;

import com.bhargavspring.demoApp.dummysync.service.MissingExternalRecordException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns a missing DummyJSON record into a clear HTTP 404 response. */
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MissingExternalRecordException.class)
    public ProblemDetail handleMissingRecord(MissingExternalRecordException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
