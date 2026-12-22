package com.cavedesvins.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_session_id", nullable = false)
    private InventorySession session;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "theoretical_quantity", precision = 12, scale = 3)
    private BigDecimal theoreticalQuantity;

    @Column(name = "counted_quantity", precision = 12, scale = 3)
    private BigDecimal countedQuantity;

    @Column(name = "difference", precision = 12, scale = 3)
    private BigDecimal difference;

    @Column(name = "notes", length = 500)
    private String notes;
}
