package com.example.posbackend.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCreateRequest {

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @NotBlank(message = "Mã sản phẩm (SKU) không được để trống")
    private String sku;

    @NotNull(message = "Giá không được để trống")
    @Min(value = 0, message = "Giá phải >= 0")
    private Double price;

    private String description;   // ✅ thêm mô tả
    private Double costPrice;     // ✅ giá vốn
    private Boolean active;       // ✅ trạng thái

    private String imageUrl;

    private Long categoryId; // có thể null
}
