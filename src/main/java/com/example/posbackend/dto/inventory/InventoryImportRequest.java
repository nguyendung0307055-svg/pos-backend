// FILE: src/main/java/com/example/posbackend/dto/inventory/InventoryImportRequest.java
package com.example.posbackend.dto.inventory;

import jakarta.validation.constraints.Min;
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
public class InventoryImportRequest {

    @NotNull(message = "productId không được để trống")
    private Long productId;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Min(value = 1, message = "Số lượng nhập phải >= 1")
    private Integer quantity;

    // Có thể null, service sẽ set "Kho chính" nếu bạn muốn
    private String warehouse;

    private String note;
}
