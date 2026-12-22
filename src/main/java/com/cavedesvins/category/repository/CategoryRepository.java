package com.cavedesvins.category.repository;

import com.cavedesvins.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrue();
    List<Category> findByParentCategoryId(Long parentId);
    boolean existsByNameAndParentCategoryId(String name, Long parentId);
}
