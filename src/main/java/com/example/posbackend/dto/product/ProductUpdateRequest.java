// FILE: src/main/java/com/example/posbackend/dto/product/ProductUpdateRequest.java
package com.example.posbackend.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductUpdateRequest {

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    // ✅ thêm để update SKU (optional)
    private String sku;

    @Min(value = 0, message = "Giá phải >= 0")
    private Double price;

    private String description;
    private Double costPrice;
    private Boolean active;

    private String imageUrl;

    private Long categoryId;
}
