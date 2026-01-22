// FILE: src/main/java/com/example/posbackend/repository/InvoiceRepository.java
package com.example.posbackend.repository;

import com.example.posbackend.entity.Invoice;
import com.example.posbackend.entity.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("""
           SELECT i
           FROM Invoice i
           WHERE (:from IS NULL OR i.createdAt >= :from)
             AND (:to IS NULL OR i.createdAt <= :to)
             AND (:cashierId IS NULL OR i.cashier.id = :cashierId)
             AND (:paymentMethod IS NULL OR i.paymentMethod = :paymentMethod)
           ORDER BY i.createdAt DESC
           """)
    Page<Invoice> searchInvoices(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("cashierId") Long cashierId,
            @Param("paymentMethod") PaymentMethod paymentMethod,
            Pageable pageable
    );

    @Query("""
           SELECT COALESCE(SUM(i.totalAmount), 0), COUNT(i)
           FROM Invoice i
           WHERE (:from IS NULL OR i.createdAt >= :from)
             AND (:to IS NULL OR i.createdAt <= :to)
           """)
    Object[] getSummary(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
           SELECT DATE(i.createdAt), COALESCE(SUM(i.totalAmount), 0)
           FROM Invoice i
           WHERE (:from IS NULL OR i.createdAt >= :from)
             AND (:to IS NULL OR i.createdAt <= :to)
           GROUP BY DATE(i.createdAt)
           ORDER BY DATE(i.createdAt)
           """)
    List<Object[]> getRevenueByDate(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
           SELECT i.cashier.id,
                  i.cashier.fullName,
                  COUNT(i),
                  COALESCE(SUM(i.totalAmount), 0)
           FROM Invoice i
           WHERE (:from IS NULL OR i.createdAt >= :from)
             AND (:to IS NULL OR i.createdAt <= :to)
           GROUP BY i.cashier.id, i.cashier.fullName
           ORDER BY COALESCE(SUM(i.totalAmount), 0) DESC
           """)
    List<Object[]> getEmployeePerformance(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
