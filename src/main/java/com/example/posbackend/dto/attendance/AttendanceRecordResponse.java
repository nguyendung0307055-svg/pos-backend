package com.example.posbackend.dto.attendance;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class AttendanceRecordResponse {

    private Long id;

    private Long userId;
    private String username;
    private String fullName;

    private LocalDate workDate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;

    private Integer totalMinutes;

    private String note;
    private boolean manualAdjust;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
