// FILE: src/main/java/com/example/posbackend/dto/inventory/InventoryAdjustRequest.java
package com.example.posbackend.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryAdjustRequest {

    @NotNull(message = "productId không được để trống")
    private Long productId;

    /**
     * Số lượng điều chỉnh (có thể âm hoặc dương):
     *  > 0 : điều chỉnh tăng
     *  < 0 : điều chỉnh giảm
     */
    @NotNull(message = "quantityChange không được để trống")
    private Integer quantityChange;

    private String note;
}
