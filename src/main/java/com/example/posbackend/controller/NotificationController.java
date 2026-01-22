// FILE: src/main/java/com/example/posbackend/controller/NotificationController.java
package com.example.posbackend.controller;

import com.example.posbackend.dto.notification.NotificationCreateRequest;
import com.example.posbackend.dto.notification.NotificationResponse;
import com.example.posbackend.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    // ✅ Cashier/Admin đều xem được
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAll() {
        return ResponseEntity.ok(notificationService.getAll());
    }

    // ✅ chỉ ADMIN được gửi
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationResponse> create(
            @Valid @RequestBody NotificationCreateRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : null;
        if (username == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(notificationService.create(request, username));
    }
}
