package com.cavedesvins.category.service;

import com.cavedesvins.category.dto.CategoryResponse;
import com.cavedesvins.category.dto.CreateCategoryRequest;
import com.cavedesvins.category.dto.UpdateCategoryRequest;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> findAll();
    CategoryResponse findById(Long id);
    CategoryResponse create(CreateCategoryRequest request);
    CategoryResponse update(Long id, UpdateCategoryRequest request);
    void delete(Long id);
}
