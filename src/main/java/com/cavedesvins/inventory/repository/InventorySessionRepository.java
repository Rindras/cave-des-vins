package com.cavedesvins.inventory.repository;

import com.cavedesvins.inventory.entity.InventorySession;
import com.cavedesvins.inventory.enums.InventoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventorySessionRepository extends JpaRepository<InventorySession, Long> {
    Page<InventorySession> findByStatus(InventoryStatus status, Pageable pageable);
}
