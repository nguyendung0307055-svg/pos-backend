package com.example.posbackend.dto.invoice;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceItemResponse {

    private Long id;

    private Long productId;
    private String productName;
    private String sku;

    private Integer quantity;
    private Double price;
    private Double subTotal;
}
