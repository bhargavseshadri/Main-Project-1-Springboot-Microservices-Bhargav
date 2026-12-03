package com.bhargavspring.demoApp.dummysync.entity;

import com.bhargavspring.demoApp.dummysync.dto.QuoteDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** JPA row for a quote; its ID matches the ID used for the remote request. */
@Entity
@Table(name = "quotes")
@Getter
@Setter
@NoArgsConstructor
public class QuoteEntity {
    @Id
    private int id;

    @Column(nullable = false, length = 2000)
    private String quote;

    @Column(nullable = false)
    private String author;

    public QuoteEntity(QuoteDto quote) {
        this.id = quote.getId();
        this.quote = quote.getQuote();
        this.author = quote.getAuthor();
    }
}
