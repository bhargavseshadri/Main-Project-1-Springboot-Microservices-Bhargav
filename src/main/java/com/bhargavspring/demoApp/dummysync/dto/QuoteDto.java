package com.bhargavspring.demoApp.dummysync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The JSON fields returned by DummyJSON's /quotes/{id} endpoint. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuoteDto {
    private int id;
    private String quote;
    private String author;
}
