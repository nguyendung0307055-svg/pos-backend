package com.example.posbackend.attendance;

public enum AttendanceStatus {
    IN_PROGRESS,    // đang mở ca
    COMPLETED,      // đã kết thúc ca
    AUTO_CLOSED,    // hệ thống tự đóng (quên logout)
    ADJUSTED        // đã chỉnh sửa thủ công
}
