// FILE: src/main/java/com/example/posbackend/repository/ProductRepository.java
package com.example.posbackend.repository;

import com.example.posbackend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Query("SELECT p FROM Product p " +
            "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(p.sku)  LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> search(@Param("keyword") String keyword, Pageable pageable);

    // POS chỉ lấy active=true
    Page<Product> findByActiveTrue(Pageable pageable);

    // POS search active=true
    @Query("SELECT p FROM Product p " +
            "WHERE p.active = true AND (" +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
            ")")
    Page<Product> searchActive(@Param("keyword") String keyword, Pageable pageable);
}
