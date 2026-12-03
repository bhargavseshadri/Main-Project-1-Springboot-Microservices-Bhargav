package com.bhargavspring.demoApp.dummysync.repository;

import com.bhargavspring.demoApp.dummysync.entity.QuoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data supplies the basic insert, update, and query operations. */
public interface QuoteRepository extends JpaRepository<QuoteEntity, Integer> {
}
