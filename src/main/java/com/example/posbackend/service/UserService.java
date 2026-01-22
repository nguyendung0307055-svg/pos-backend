// FILE: src/main/java/com/example/posbackend/service/UserService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.user.*;

import java.util.List;

public interface UserService {

    List<UserResponse> getAll();

    UserResponse getById(Long id);

    // Admin tạo user chung (nếu bạn vẫn muốn giữ)
    UserResponse create(UserCreateRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);

    // ✅ Admin tạo tài khoản CASHIER (ép role CASHIER)
    UserResponse createCashier(UserCreateRequest request);

    // ✅ Admin kích hoạt / vô hiệu hoá
    UserResponse setActive(Long id, boolean active);

    // ✅ Admin reset password set thẳng password mới
    UserResponse resetPassword(Long id, String newPassword);
}
