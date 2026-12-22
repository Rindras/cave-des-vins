package com.cavedesvins.partnership.entity;

import com.cavedesvins.common.entity.BaseEntity;
import com.cavedesvins.partnership.enums.DistributionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profit_distributions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfitDistribution extends BaseEntity {

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "net_distributable_profit", nullable = false, precision = 15, scale = 2)
    private BigDecimal netDistributableProfit;

    @Column(name = "reinvestment_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal reinvestmentPercentage;

    @Column(name = "distribution_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal distributionPercentage;

    @Column(name = "total_reinvestment", precision = 15, scale = 2)
    private BigDecimal totalReinvestment;

    @Column(name = "total_distribution", precision = 15, scale = 2)
    private BigDecimal totalDistribution;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DistributionStatus status = DistributionStatus.DRAFT;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @OneToMany(mappedBy = "distribution", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProfitDistributionItem> items = new ArrayList<>();
}
