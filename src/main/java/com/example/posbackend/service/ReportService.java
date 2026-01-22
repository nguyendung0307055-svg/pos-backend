// FILE: src/main/java/com/example/posbackend/service/ReportService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.report.DashboardResponse;
import com.example.posbackend.dto.report.DashboardSummaryResponse;
import com.example.posbackend.dto.report.EmployeePerformanceResponse;
import com.example.posbackend.dto.report.RevenueByDateResponse;
import com.example.posbackend.dto.report.TopProductResponse;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    DashboardSummaryResponse getSummary(LocalDate fromDate, LocalDate toDate);

    List<RevenueByDateResponse> getRevenueByDate(LocalDate fromDate, LocalDate toDate);

    List<TopProductResponse> getTopProducts(LocalDate fromDate, LocalDate toDate, int limit);

    List<EmployeePerformanceResponse> getEmployeePerformance(LocalDate fromDate, LocalDate toDate);

    // ✅ THÊM HÀM DASHBOARD TỔNG HỢP
    DashboardResponse getDashboard(LocalDate fromDate, LocalDate toDate);
}
