package com.example.posbackend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "invoice_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double price;

    @Column(
        name = "sub_total",
        nullable = false,
        insertable = true,
        updatable = true
    )
    private Double subTotal;

    @PrePersist
    @PreUpdate
    public void calcSubTotal() {
        if (price == null || quantity == null) {
            this.subTotal = 0d;
        } else {
            this.subTotal = price * quantity;
        }
    }
}
