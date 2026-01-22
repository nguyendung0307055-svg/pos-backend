// FILE: src/main/java/com/example/posbackend/service/impl/ReportServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.report.DashboardResponse;
import com.example.posbackend.dto.report.DashboardSummaryResponse;
import com.example.posbackend.dto.report.EmployeePerformanceResponse;
import com.example.posbackend.dto.report.RevenueByDateResponse;
import com.example.posbackend.dto.report.TopProductResponse;
import com.example.posbackend.repository.InvoiceItemRepository;
import com.example.posbackend.repository.InvoiceRepository;
import com.example.posbackend.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;

    private LocalDateTime toStart(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private LocalDateTime toEnd(LocalDate date) {
        return date == null ? null : date.atTime(LocalTime.MAX);
    }

    @Override
    public DashboardSummaryResponse getSummary(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = toStart(fromDate);
        LocalDateTime to = toEnd(toDate);

        Object[] row = invoiceRepository.getSummary(from, to);
        if (row == null || row.length < 2) {
            return new DashboardSummaryResponse(BigDecimal.ZERO, 0L);
        }

        BigDecimal totalRevenue = BigDecimal.ZERO;
        if (row[0] != null && row[0] instanceof Number number) {
            totalRevenue = BigDecimal.valueOf(number.doubleValue());
        }

        long invoiceCount = 0L;
        if (row[1] != null && row[1] instanceof Number number) {
            invoiceCount = number.longValue();
        }

        return new DashboardSummaryResponse(totalRevenue, invoiceCount);
    }

    @Override
    public List<RevenueByDateResponse> getRevenueByDate(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = toStart(fromDate);
        LocalDateTime to = toEnd(toDate);

        List<Object[]> rows = invoiceRepository.getRevenueByDate(from, to);
        List<RevenueByDateResponse> result = new ArrayList<>();

        for (Object[] row : rows) {
            Object col0 = row[0];

            LocalDate date;
            if (col0 instanceof LocalDate ld) {
                date = ld;
            } else if (col0 instanceof Date sqlDate) {
                date = sqlDate.toLocalDate();
            } else if (col0 instanceof LocalDateTime ldt) {
                date = ldt.toLocalDate();
            } else {
                date = LocalDate.parse(col0.toString());
            }

            BigDecimal revenue = BigDecimal.ZERO;
            if (row[1] != null && row[1] instanceof Number number) {
                revenue = BigDecimal.valueOf(number.doubleValue());
            }

            result.add(new RevenueByDateResponse(date.toString(), revenue));
        }

        return result;
    }

    @Override
    public List<TopProductResponse> getTopProducts(LocalDate fromDate, LocalDate toDate, int limit) {
        LocalDateTime from = toStart(fromDate);
        LocalDateTime to = toEnd(toDate);

        if (limit <= 0) {
            limit = 5;
        }

        List<Object[]> rows = invoiceItemRepository.getTopProducts(from, to, PageRequest.of(0, limit));
        List<TopProductResponse> result = new ArrayList<>();

        for (Object[] row : rows) {
            Long productId = (Long) row[0];
            String name = (String) row[1];
            String sku = (String) row[2];

            long quantity = 0L;
            if (row[3] != null && row[3] instanceof Number number) {
                quantity = number.longValue();
            }

            BigDecimal totalRevenue = BigDecimal.ZERO;
            if (row[4] != null && row[4] instanceof Number number) {
                totalRevenue = BigDecimal.valueOf(number.doubleValue());
            }

            result.add(new TopProductResponse(productId, name, sku, quantity, totalRevenue));
        }

        return result;
    }

    @Override
    public List<EmployeePerformanceResponse> getEmployeePerformance(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = toStart(fromDate);
        LocalDateTime to = toEnd(toDate);

        List<Object[]> rows = invoiceRepository.getEmployeePerformance(from, to);
        List<EmployeePerformanceResponse> result = new ArrayList<>();

        for (Object[] row : rows) {
            Long userId = (Long) row[0];
            String fullName = (String) row[1];

            long invoiceCount = 0L;
            if (row[2] != null && row[2] instanceof Number number) {
                invoiceCount = number.longValue();
            }

            BigDecimal totalRevenue = BigDecimal.ZERO;
            if (row[3] != null && row[3] instanceof Number number) {
                totalRevenue = BigDecimal.valueOf(number.doubleValue());
            }

            result.add(new EmployeePerformanceResponse(userId, fullName, invoiceCount, totalRevenue));
        }

        return result;
    }

    @Override
    public DashboardResponse getDashboard(LocalDate fromDate, LocalDate toDate) {
        // Dùng lại các hàm nhỏ bên trên để tránh trùng logic
        DashboardSummaryResponse summary = getSummary(fromDate, toDate);
        List<RevenueByDateResponse> dailyRevenue = getRevenueByDate(fromDate, toDate);
        List<TopProductResponse> topProducts = getTopProducts(fromDate, toDate, 5);
        List<EmployeePerformanceResponse> employeePerformance = getEmployeePerformance(fromDate, toDate);

        return DashboardResponse.builder()
                .totalRevenue(summary.getTotalRevenue())
                .invoiceCount(summary.getInvoiceCount())
                .dailyRevenue(dailyRevenue)
                .topProducts(topProducts)
                .employeePerformance(employeePerformance)
                .build();
    }
}
