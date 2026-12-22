package com.cavedesvins.cash.entity;

import com.cavedesvins.common.entity.BaseEntity;
import com.cavedesvins.cash.enums.CashRegisterType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cash_registers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashRegister extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "register_type", nullable = false, length = 30)
    private CashRegisterType registerType;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
