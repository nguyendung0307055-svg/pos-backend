package com.example.posbackend.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO tổng hợp cho Dashboard:
 * {
 *   "totalRevenue": 206000.0,
 *   "invoiceCount": 10,
 *   "dailyRevenue": [...],
 *   "topProducts": [...],
 *   "employeePerformance": [...]
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    private BigDecimal totalRevenue;
    private long invoiceCount;

    private List<RevenueByDateResponse> dailyRevenue;
    private List<TopProductResponse> topProducts;
    private List<EmployeePerformanceResponse> employeePerformance;
}
