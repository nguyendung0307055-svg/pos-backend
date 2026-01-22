package com.example.posbackend.service;

import com.example.posbackend.dto.attendance.AttendanceRecordResponse;
import com.example.posbackend.dto.attendance.AttendanceUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AttendanceService {

    AttendanceRecordResponse checkIn(Long userId);

    AttendanceRecordResponse checkOut(Long userId);

    Page<AttendanceRecordResponse> search(LocalDate from, LocalDate to, Long userId, Pageable pageable);

    AttendanceRecordResponse updateRecord(AttendanceUpdateRequest request);
}
