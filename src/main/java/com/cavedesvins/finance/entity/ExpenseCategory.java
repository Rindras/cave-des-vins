package com.cavedesvins.finance.entity;

import com.cavedesvins.common.entity.BaseEntity;
import com.cavedesvins.finance.enums.ExpenseType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "expense_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseCategory extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "expense_type", nullable = false, length = 20)
    private ExpenseType expenseType;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
