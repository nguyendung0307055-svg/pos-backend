package com.example.posbackend.attendance;

public enum AttendanceSource {
    AUTO_LOGIN,     // tạo từ login / auto checkin
    MANUAL,         // admin tạo thủ công
    ADJUSTED        // record được chỉnh tay
}
