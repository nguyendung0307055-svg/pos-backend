package com.example.posbackend.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO doanh thu theo ngày.
 * JSON ví dụ:
 * { "date": "2025-11-26", "revenue": 30000.0 }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueByDateResponse {

    private String date;
    private BigDecimal revenue;
}
