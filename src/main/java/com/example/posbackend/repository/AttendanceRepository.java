package com.example.posbackend.repository;

import com.example.posbackend.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findFirstByUser_IdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(Long userId);

    Page<Attendance> findByWorkDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    Page<Attendance> findByUser_IdAndWorkDateBetween(Long userId, LocalDate from, LocalDate to, Pageable pageable);
}
