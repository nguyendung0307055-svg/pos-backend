package com.example.posbackend.service;

import com.example.posbackend.dto.category.CategoryCreateRequest;
import com.example.posbackend.dto.category.CategoryResponse;
import com.example.posbackend.dto.category.CategoryUpdateRequest;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAll();

    CategoryResponse getById(Long id);

    CategoryResponse create(CategoryCreateRequest request);

    CategoryResponse update(Long id, CategoryUpdateRequest request);

    void delete(Long id);
}
