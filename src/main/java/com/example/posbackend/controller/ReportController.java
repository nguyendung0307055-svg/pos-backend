// FILE: src/main/java/com/example/posbackend/controller/ReportController.java
package com.example.posbackend.controller;

import com.example.posbackend.dto.report.DashboardResponse;
import com.example.posbackend.dto.report.DashboardSummaryResponse;
import com.example.posbackend.dto.report.EmployeePerformanceResponse;
import com.example.posbackend.dto.report.RevenueByDateResponse;
import com.example.posbackend.dto.report.TopProductResponse;
import com.example.posbackend.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate
    ) {
        return reportService.getSummary(fromDate, toDate);
    }

    @GetMapping("/revenue-by-date")
    public List<RevenueByDateResponse> getRevenueByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate
    ) {
        return reportService.getRevenueByDate(fromDate, toDate);
    }

    @GetMapping("/top-products")
    public List<TopProductResponse> getTopProducts(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            @RequestParam(defaultValue = "5")
            int limit
    ) {
        return reportService.getTopProducts(fromDate, toDate, limit);
    }

    @GetMapping("/employee-performance")
    public List<EmployeePerformanceResponse> getEmployeePerformance(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate
    ) {
        return reportService.getEmployeePerformance(fromDate, toDate);
    }

    // ✅ ENDPOINT TỔNG HỢP DASHBOARD
    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate
    ) {
        return reportService.getDashboard(fromDate, toDate);
    }
}
