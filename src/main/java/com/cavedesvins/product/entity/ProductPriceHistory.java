package com.cavedesvins.product.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_price_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductPriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "previous_purchase_price", precision = 15, scale = 2)
    private BigDecimal previousPurchasePrice;

    @Column(name = "new_purchase_price", precision = 15, scale = 2)
    private BigDecimal newPurchasePrice;

    @Column(name = "previous_selling_price", precision = 15, scale = 2)
    private BigDecimal previousSellingPrice;

    @Column(name = "new_selling_price", precision = 15, scale = 2)
    private BigDecimal newSellingPrice;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @Column(name = "reason", length = 500)
    private String reason;
}
