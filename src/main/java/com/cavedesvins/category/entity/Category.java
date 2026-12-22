package com.cavedesvins.category.entity;

import com.cavedesvins.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends AuditableEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "parent_category_id")
    private Long parentCategoryId;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
