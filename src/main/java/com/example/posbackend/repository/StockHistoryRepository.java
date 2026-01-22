// FILE: src/main/java/com/example/posbackend/repository/StockHistoryRepository.java
package com.example.posbackend.repository;

import com.example.posbackend.entity.StockHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockHistoryRepository extends JpaRepository<StockHistory, Long> {

    Page<StockHistory> findByProductId(Long productId, Pageable pageable);
}
