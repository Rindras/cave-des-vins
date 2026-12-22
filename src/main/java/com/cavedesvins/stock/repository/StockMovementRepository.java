package com.cavedesvins.stock.repository;

import com.cavedesvins.stock.entity.StockMovement;
import com.cavedesvins.stock.enums.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    Page<StockMovement> findByProductId(Long productId, Pageable pageable);
    Page<StockMovement> findByMovementType(MovementType type, Pageable pageable);
    boolean existsByOperationUuid(String operationUuid);
}
