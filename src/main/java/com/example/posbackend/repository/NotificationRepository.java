// FILE: src/main/java/com/example/posbackend/repository/NotificationRepository.java
package com.example.posbackend.repository;

import com.example.posbackend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
