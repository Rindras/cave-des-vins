package com.cavedesvins.cash.repository;

import com.cavedesvins.cash.entity.CashSession;
import com.cavedesvins.cash.enums.CashSessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CashSessionRepository extends JpaRepository<CashSession, Long> {
    Optional<CashSession> findByCashRegisterIdAndStatus(Long registerId, CashSessionStatus status);
    Optional<CashSession> findFirstByStatus(CashSessionStatus status);
    Page<CashSession> findByCashRegisterId(Long registerId, Pageable pageable);
}
