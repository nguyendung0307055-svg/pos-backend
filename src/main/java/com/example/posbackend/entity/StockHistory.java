// FILE: src/main/java/com/example/posbackend/entity/StockHistory.java
package com.example.posbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sản phẩm liên quan
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Lưu SKU tại thời điểm nhập / điều chỉnh (cho dễ xem log)
    @Column(length = 100)
    private String sku;

    // Loại biến động: IMPORT / ADJUST_UP / ADJUST_DOWN / SALE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockType type;

    // Số lượng thay đổi (+/-)
    @Column(name = "quantity_change", nullable = false)
    private Integer quantityChange;

    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Người tạo log – CHO PHÉP NULL để không dính lỗi FK nếu chưa set user
    @Column(name = "created_by")
    private Long createdBy;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
