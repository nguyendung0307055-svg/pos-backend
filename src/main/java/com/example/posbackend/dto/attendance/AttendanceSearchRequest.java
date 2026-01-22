package com.example.posbackend.dto.attendance;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AttendanceSearchRequest {
    private Long userId;       // optional
    private LocalDate from;    // optional, default = today - 30 days
    private LocalDate to;      // optional, default = today
    private int page = 0;
    private int size = 20;
}
