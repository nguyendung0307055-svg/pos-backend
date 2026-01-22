// FILE: src/main/java/com/example/posbackend/repository/InvoiceItemRepository.java
package com.example.posbackend.repository;

import com.example.posbackend.entity.InvoiceItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {

    @Query("""
           select
               p.id,
               p.name,
               p.sku,
               sum(ii.quantity) as totalQty,
               sum(ii.quantity * ii.price) as totalRevenue
           from InvoiceItem ii
               join ii.invoice i
               join ii.product p
           where (:from is null or i.createdAt >= :from)
             and (:to   is null or i.createdAt <= :to)
           group by p.id, p.name, p.sku
           order by totalQty desc
           """)
    List<Object[]> getTopProducts(@Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to,
                                  Pageable pageable);
}
