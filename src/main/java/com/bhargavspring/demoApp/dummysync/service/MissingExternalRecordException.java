package com.bhargavspring.demoApp.dummysync.service;

/** Signals that DummyJSON returned 404 for a requested record. */
public class MissingExternalRecordException extends RuntimeException {
    public MissingExternalRecordException(String message) {
        super(message);
    }
}
