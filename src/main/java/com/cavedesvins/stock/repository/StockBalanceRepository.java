package com.cavedesvins.stock.repository;

import com.cavedesvins.stock.entity.StockBalance;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockBalanceRepository extends JpaRepository<StockBalance, Long> {
    Optional<StockBalance> findByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockBalance s WHERE s.productId = :productId")
    Optional<StockBalance> findByProductIdWithLock(Long productId);

    @Query("SELECT s FROM StockBalance s WHERE s.quantity <= (SELECT p.minimumStock FROM Product p WHERE p.id = s.productId)")
    List<StockBalance> findLowStockBalances();
}
