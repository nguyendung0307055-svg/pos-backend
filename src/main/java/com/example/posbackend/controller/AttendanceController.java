package com.example.posbackend.controller;

import com.example.posbackend.dto.attendance.AttendanceRecordResponse;
import com.example.posbackend.dto.attendance.AttendanceUpdateRequest;
import com.example.posbackend.dto.user.UserResponse;
import com.example.posbackend.service.AttendanceService;
import com.example.posbackend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final AuthService authService;

    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public ResponseEntity<AttendanceRecordResponse> checkInForCurrentUser() {
        UserResponse current = authService.getCurrentUser();
        AttendanceRecordResponse record = attendanceService.checkIn(current.getId());
        return ResponseEntity.ok(record);
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public ResponseEntity<AttendanceRecordResponse> checkOutForCurrentUser() {
        UserResponse current = authService.getCurrentUser();
        AttendanceRecordResponse record = attendanceService.checkOut(current.getId());
        return ResponseEntity.ok(record);
    }

    @GetMapping("/records")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AttendanceRecordResponse>> search(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AttendanceRecordResponse> result =
                attendanceService.search(from, to, userId, pageable);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/records/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AttendanceRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceUpdateRequest request
    ) {
        request.setId(id);
        AttendanceRecordResponse updated = attendanceService.updateRecord(request);
        return ResponseEntity.ok(updated);
    }
}
