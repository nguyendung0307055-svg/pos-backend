// FILE: src/main/java/com/example/posbackend/entity/Inventory.java
package com.example.posbackend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(length = 100)
    private String sku;

    @Column(nullable = false)
    private Integer quantity;

    private String warehouse;

    @PrePersist
    protected void onCreate() {
        if (sku == null && product != null) {
            sku = product.getSku();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (sku == null && product != null) {
            sku = product.getSku();
        }
    }
}
