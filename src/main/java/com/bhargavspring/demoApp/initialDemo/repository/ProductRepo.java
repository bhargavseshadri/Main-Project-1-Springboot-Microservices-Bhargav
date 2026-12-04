package com.bhargavspring.demoApp.initialDemo.repository;

import com.bhargavspring.demoApp.initialDemo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepo extends JpaRepository<Product, Integer> { //Product - our Primary Key, Integer - Type of our Primary Key

}
