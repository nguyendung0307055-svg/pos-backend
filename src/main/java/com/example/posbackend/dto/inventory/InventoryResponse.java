// FILE: src/main/java/com/example/posbackend/dto/inventory/InventoryResponse.java
package com.example.posbackend.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {

    private Long id;           // id của bản ghi tồn kho
    private Long productId;    // id sản phẩm
    private String productName;
    private String sku;
    private Integer quantity;
    private String warehouse;

    // ✅ NEW: ảnh sản phẩm
    private String imageUrl;
}
