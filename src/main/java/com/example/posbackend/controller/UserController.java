// FILE: src/main/java/com/example/posbackend/controller/UserController.java
package com.example.posbackend.controller;

import com.example.posbackend.dto.user.*;
import com.example.posbackend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    // ✅ ADMIN mới được xem danh sách user
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAll();
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getById(id);
        return ResponseEntity.ok(user);
    }

    // (Giữ nếu bạn vẫn muốn tạo user kiểu chung)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        UserResponse created = userService.create(request);
        return ResponseEntity.ok(created);
    }

    // ✅ Admin tạo CASHIER (ép role CASHIER)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cashiers")
    public ResponseEntity<UserResponse> createCashier(
            @Valid @RequestBody UserCreateRequest request
    ) {
        UserResponse created = userService.createCashier(request);
        return ResponseEntity.ok(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        UserResponse updated = userService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    // ✅ Kích hoạt / vô hiệu hoá
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/active")
    public ResponseEntity<UserResponse> setActive(
            @PathVariable Long id,
            @RequestBody SetActiveRequest request
    ) {
        UserResponse updated = userService.setActive(id, request.isActive());
        return ResponseEntity.ok(updated);
    }

    // ✅ Reset password: set thẳng password mới
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/reset-password")
    public ResponseEntity<UserResponse> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        UserResponse updated = userService.resetPassword(id, request.getNewPassword());
        return ResponseEntity.ok(updated);
    }

    // (Nếu bạn vẫn muốn xoá hẳn)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
