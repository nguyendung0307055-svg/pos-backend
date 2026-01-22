package com.example.posbackend.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO hiệu suất nhân viên.
 * JSON ví dụ:
 * {
 *   "employeeId": 2,
 *   "employeeName": "Thu ngân 1",
 *   "invoiceCount": 5,
 *   "totalRevenue": 128000.0
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeePerformanceResponse {

    private Long employeeId;
    private String employeeName;
    private long invoiceCount;
    private BigDecimal totalRevenue;
}
