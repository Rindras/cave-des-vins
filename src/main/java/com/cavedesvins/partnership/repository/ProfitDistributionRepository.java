package com.cavedesvins.partnership.repository;

import com.cavedesvins.partnership.entity.ProfitDistribution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfitDistributionRepository extends JpaRepository<ProfitDistribution, Long> {
    Page<ProfitDistribution> findAll(Pageable pageable);
}
