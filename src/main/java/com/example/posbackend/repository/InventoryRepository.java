package com.example.posbackend.repository;

import com.example.posbackend.entity.Inventory;
import com.example.posbackend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProduct(Product product);

    boolean existsByProduct(Product product);

    @Query("""
        SELECT i FROM Inventory i
        LEFT JOIN i.product p
        WHERE
          (:keyword IS NULL OR :keyword = ''
           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(p.sku)  LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(i.warehouse) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
    """)
    Page<Inventory> search(@Param("keyword") String keyword, Pageable pageable);
}
