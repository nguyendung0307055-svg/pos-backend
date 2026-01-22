// FILE: src/main/java/com/example/posbackend/entity/Product.java
package com.example.posbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Column(nullable = false)
    private Double price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "cost_price")
    private Double costPrice;

    @Column(nullable = false)
    private Boolean active = true;

    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // ✅ PROMOTION FIELDS
    @Column(name = "discount_percent")
    private Integer discountPercent; // 0..90

    @Column(name = "discount_active")
    private Boolean discountActive = false;

    @Column(name = "discount_note")
    private String discountNote;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;

        if (active == null) active = true;
        if (discountActive == null) discountActive = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (active == null) active = true;
        if (discountActive == null) discountActive = false;
    }

    @Transient
    public Double getFinalPrice() {
        double p = price == null ? 0 : price;
        if (Boolean.TRUE.equals(discountActive) && discountPercent != null && discountPercent > 0) {
            double pct = discountPercent / 100.0;
            double fp = p * (1.0 - pct);
            // làm tròn 0 chữ số (tuỳ bạn), mình để double raw
            return fp;
        }
        return p;
    }
}
