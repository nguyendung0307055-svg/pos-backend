package com.example.posbackend.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO tổng quan: tổng doanh thu + số hóa đơn.
 * Dùng cho /api/reports/summary và được gộp vào DashboardResponse.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalRevenue;
    private long invoiceCount;
}
