package com.cavedesvins.synchronization.repository;

import com.cavedesvins.synchronization.entity.SyncOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SyncOperationRepository extends JpaRepository<SyncOperation, Long> {
    Optional<SyncOperation> findByOperationUuid(String operationUuid);
    boolean existsByOperationUuid(String operationUuid);
}
