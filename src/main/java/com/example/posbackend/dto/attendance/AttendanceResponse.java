package com.example.posbackend.dto.attendance;

import com.example.posbackend.attendance.AttendanceSource;
import com.example.posbackend.attendance.AttendanceStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AttendanceResponse {
    private Long id;
    private Long userId;
    private String username;
    private String fullName;

    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private Long totalMinutes;

    private AttendanceStatus status;
    private AttendanceSource source;

    private String note;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
