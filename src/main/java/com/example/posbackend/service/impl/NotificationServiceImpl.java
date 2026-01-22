// FILE: src/main/java/com/example/posbackend/service/impl/NotificationServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.notification.NotificationCreateRequest;
import com.example.posbackend.dto.notification.NotificationResponse;
import com.example.posbackend.entity.Notification;
import com.example.posbackend.entity.User;
import com.example.posbackend.repository.NotificationRepository;
import com.example.posbackend.repository.UserRepository;
import com.example.posbackend.service.NotificationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public NotificationResponse create(NotificationCreateRequest request, String username) {
        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user: " + username));

        Notification n = Notification.builder()
                .message(request.getMessage().trim())
                .createdBy(admin)
                .build();

        Notification saved = notificationRepository.save(n);
        return map(saved);
    }

    @Override
    public List<NotificationResponse> getAll() {
        return notificationRepository.findAll().stream()
                .sorted(Comparator.comparing(Notification::getId).reversed())
                .map(this::map)
                .toList();
    }

    private NotificationResponse map(Notification n) {
        Long byId = n.getCreatedBy() != null ? n.getCreatedBy().getId() : null;
        String byName = n.getCreatedBy() != null ? (n.getCreatedBy().getFullName() != null ? n.getCreatedBy().getFullName() : n.getCreatedBy().getUsername()) : "ADMIN";

        return NotificationResponse.builder()
                .id(n.getId())
                .message(n.getMessage())
                .createdAt(n.getCreatedAt())
                .createdById(byId)
                .createdByName(byName)
                .build();
    }
}
