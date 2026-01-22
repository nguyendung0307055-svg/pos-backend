package com.example.posbackend.service.impl;

import com.example.posbackend.dto.attendance.AttendanceRecordResponse;
import com.example.posbackend.dto.attendance.AttendanceUpdateRequest;
import com.example.posbackend.entity.Attendance;
import com.example.posbackend.entity.User;
import com.example.posbackend.repository.AttendanceRepository;
import com.example.posbackend.repository.UserRepository;
import com.example.posbackend.service.AttendanceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    @Override
    public AttendanceRecordResponse checkIn(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user id=" + userId));

        // Nếu đã có ca đang mở thì trả luôn, không tạo thêm
        Attendance existing = attendanceRepository
                .findFirstByUser_IdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(userId)
                .orElse(null);

        if (existing != null) {
            return map(existing);
        }

        LocalDateTime now = LocalDateTime.now();

        Attendance att = Attendance.builder()
                .user(user)
                .workDate(now.toLocalDate())
                .checkInTime(now)
                .status("OPEN")
                .source("LOGIN")
                .manualAdjust(false)
                .build();

        Attendance saved = attendanceRepository.save(att);
        return map(saved);
    }

    @Override
    public AttendanceRecordResponse checkOut(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user id=" + userId));

        Attendance att = attendanceRepository
                .findFirstByUser_IdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(user.getId())
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy ca đang mở để checkout."));

        LocalDateTime now = LocalDateTime.now();
        att.setCheckOutTime(now);

        if (att.getCheckInTime() != null) {
            long minutes = Duration.between(att.getCheckInTime(), now).toMinutes();
            if (minutes < 0) minutes = 0;
            att.setTotalMinutes((int) minutes);
        }

        att.setStatus("CLOSED");

        Attendance saved = attendanceRepository.save(att);
        return map(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceRecordResponse> search(LocalDate from, LocalDate to, Long userId, Pageable pageable) {
        if (from == null && to == null) {
            to = LocalDate.now();
            from = to.minusDays(30);
        } else if (from == null) {
            from = to.minusDays(30);
        } else if (to == null) {
            to = from;
        }

        if (to.isBefore(from)) {
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }

        Page<Attendance> page;
        if (userId != null) {
            page = attendanceRepository.findByUser_IdAndWorkDateBetween(userId, from, to, pageable);
        } else {
            page = attendanceRepository.findByWorkDateBetween(from, to, pageable);
        }

        return page.map(this::map);
    }

    @Override
    public AttendanceRecordResponse updateRecord(AttendanceUpdateRequest request) {
        Attendance att = attendanceRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy chấm công id=" + request.getId()));

        if (request.getCheckInTime() != null) {
            att.setCheckInTime(request.getCheckInTime());
            att.setWorkDate(request.getCheckInTime().toLocalDate());
        }
        if (request.getCheckOutTime() != null) {
            att.setCheckOutTime(request.getCheckOutTime());
        }

        if (request.getTotalMinutes() != null) {
            att.setTotalMinutes(request.getTotalMinutes());
        } else if (att.getCheckInTime() != null && att.getCheckOutTime() != null) {
            long minutes = Duration.between(att.getCheckInTime(), att.getCheckOutTime()).toMinutes();
            if (minutes < 0) minutes = 0;
            att.setTotalMinutes((int) minutes);
        }

        att.setNote(request.getNote());
        att.setManualAdjust(true);
        att.setSource("ADMIN_ADJUST");

        Attendance saved = attendanceRepository.save(att);
        return map(saved);
    }

    // ===== Helper map =====
    private AttendanceRecordResponse map(Attendance a) {
        Long userId = null;
        String username = null;
        String fullName = null;

        if (a.getUser() != null) {
            userId = a.getUser().getId();
            username = a.getUser().getUsername();
            fullName = a.getUser().getFullName();
        }

        return AttendanceRecordResponse.builder()
                .id(a.getId())
                .userId(userId)
                .username(username)
                .fullName(fullName)
                .workDate(a.getWorkDate())
                .checkInTime(a.getCheckInTime())
                .checkOutTime(a.getCheckOutTime())
                .totalMinutes(a.getTotalMinutes())
                .note(a.getNote())
                .manualAdjust(a.isManualAdjust())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
