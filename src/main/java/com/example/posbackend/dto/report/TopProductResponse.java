package com.example.posbackend.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO top sản phẩm bán chạy.
 * JSON ví dụ:
 * {
 *   "productId": 1,
 *   "productName": "Coca Cola lon 330ml",
 *   "sku": "COC-330",
 *   "quantitySold": 6,
 *   "revenue": 60000.0
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopProductResponse {

    private Long productId;
    private String productName;
    private String sku;
    private long quantitySold;
    private BigDecimal revenue;
}
