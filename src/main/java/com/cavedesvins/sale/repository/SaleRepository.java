package com.cavedesvins.sale.repository;

import com.cavedesvins.sale.entity.Sale;
import com.cavedesvins.sale.enums.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    Optional<Sale> findByOperationUuid(String operationUuid);
    Page<Sale> findByStatus(SaleStatus status, Pageable pageable);
    Page<Sale> findByUserId(Long userId, Pageable pageable);
    Page<Sale> findBySaleDateBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE s.status = 'COMPLETED' AND s.saleDate BETWEEN :from AND :to")
    BigDecimal sumTotalBetween(LocalDateTime from, LocalDateTime to);
}
