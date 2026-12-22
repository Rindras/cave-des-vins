package com.cavedesvins.category.service.impl;

import com.cavedesvins.category.dto.CategoryResponse;
import com.cavedesvins.category.dto.CreateCategoryRequest;
import com.cavedesvins.category.dto.UpdateCategoryRequest;
import com.cavedesvins.category.entity.Category;
import com.cavedesvins.category.repository.CategoryRepository;
import com.cavedesvins.category.service.CategoryService;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public CategoryResponse findById(Long id) {
        return toResponse(findCategoryById(id));
    }

    @Override
    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {
        if (request.parentCategoryId() != null && !categoryRepository.existsById(request.parentCategoryId())) {
            throw new ResourceNotFoundException("Category", request.parentCategoryId());
        }
        Category category = Category.builder()
                .name(request.name())
                .description(request.description())
                .parentCategoryId(request.parentCategoryId())
                .build();
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        Category category = findCategoryById(id);
        if (request.name() != null) category.setName(request.name());
        if (request.description() != null) category.setDescription(request.description());
        if (request.parentCategoryId() != null) category.setParentCategoryId(request.parentCategoryId());
        if (request.active() != null) category.setActive(request.active());
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) throw new ResourceNotFoundException("Category", id);
        categoryRepository.deleteById(id);
    }

    private Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(),
                c.getParentCategoryId(), c.isActive(), c.getCreatedAt());
    }
}
