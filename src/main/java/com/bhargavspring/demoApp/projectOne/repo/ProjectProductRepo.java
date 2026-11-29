package com.bhargavspring.demoApp.projectOne.repo;

import com.bhargavspring.demoApp.projectOne.model.ProjectProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectProductRepo extends JpaRepository<ProjectProduct, Integer> {

    @Query("SELECT p FROM ProjectProduct p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.desc) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<ProjectProduct> searchProducts(@Param("keyword") String keyword);

}
