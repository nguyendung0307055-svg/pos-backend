// FILE: src/main/java/com/example/posbackend/dto/inventory/StockHistoryResponse.java
package com.example.posbackend.dto.inventory;

import com.example.posbackend.entity.StockType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockHistoryResponse {

    private Long id;

    private Long productId;
    private String productName;
    private String sku;

    private StockType type;
    private Integer quantityChange;

    private String note;

    private LocalDateTime createdAt;
}
