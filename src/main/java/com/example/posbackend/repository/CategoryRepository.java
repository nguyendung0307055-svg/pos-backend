package com.example.posbackend.repository;

import com.example.posbackend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Dùng để kiểm tra trùng tên trong CategoryServiceImpl
    boolean existsByNameIgnoreCase(String name);

    // Dùng cho import Excel: tìm category theo tên (không phân biệt hoa thường)
    Optional<Category> findByNameIgnoreCase(String name);
}
