// FILE: src/main/java/com/example/posbackend/service/impl/UserServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.user.UserCreateRequest;
import com.example.posbackend.dto.user.UserResponse;
import com.example.posbackend.dto.user.UserUpdateRequest;
import com.example.posbackend.entity.Role;
import com.example.posbackend.entity.User;
import com.example.posbackend.repository.UserRepository;
import com.example.posbackend.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getById(Long id) {
        User user = findByIdOrThrow(id);
        return mapToResponse(user);
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        Set<Role> roles = request.getRoles() == null
                ? Set.of(Role.CASHIER)
                : request.getRoles();

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .roles(roles)
                .active(true)
                .build();

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public UserResponse createCashier(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .roles(Set.of(Role.CASHIER)) // ✅ ép CASHIER
                .active(true)
                .build();

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findByIdOrThrow(id);

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            user.setRoles(request.getRoles());
        }

        User updated = userRepository.save(user);
        return mapToResponse(updated);
    }

    @Override
    public UserResponse setActive(Long id, boolean active) {
        User user = findByIdOrThrow(id);
        user.setActive(active);
        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public UserResponse resetPassword(Long id, String newPassword) {
        User user = findByIdOrThrow(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public void delete(Long id) {
        User user = findByIdOrThrow(id);
        userRepository.delete(user);
    }

    private User findByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user với id = " + id));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(user.getRoles())
                .active(user.isActive())
                .build();
    }
}
