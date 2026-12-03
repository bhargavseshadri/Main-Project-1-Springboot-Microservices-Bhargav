package com.bhargavspring.demoApp.dummysync.client;

import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import com.bhargavspring.demoApp.dummysync.dto.TodoDto;
import com.bhargavspring.demoApp.dummysync.service.MissingExternalRecordException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Small client for the two DummyJSON resources used by this learning project. */
@Component
public class DummyJsonClient {
    private final RestClient restClient;

    public DummyJsonClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public TodoDto getTodo(int id) {
        try {
            return restClient.get().uri("/todos/{id}", id).retrieve().body(TodoDto.class);
        } catch (RestClientResponseException exception) {
            throw translateNotFound("todo", id, exception);
        }
    }

    public QuoteDto getQuote(int id) {
        try {
            return restClient.get().uri("/quotes/{id}", id).retrieve().body(QuoteDto.class);
        } catch (RestClientResponseException exception) {
            throw translateNotFound("quote", id, exception);
        }
    }

    // A 404 means the public dataset has no such record, so retries cannot help.
    private RuntimeException translateNotFound(String recordType, int id, RestClientResponseException exception) {
        if (exception.getStatusCode().value() == 404) {
            return new MissingExternalRecordException("DummyJSON has no " + recordType + " with ID " + id);
        }
        return exception;
    }
}
