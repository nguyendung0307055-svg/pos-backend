// FILE: src/main/java/com/example/posbackend/dto/product/ProductResponse.java
package com.example.posbackend.dto.product;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String sku;
    private Double price;

    private String description;
    private Double costPrice;
    private Boolean active;

    private String imageUrl;

    private Long categoryId;
    private String categoryName;

    private Integer quantity;

    // ✅ PROMOTION
    private Integer discountPercent;
    private Boolean discountActive;
    private String discountNote;

    // ✅ computed for FE
    private Double finalPrice;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
