package com.cavedesvins.partnership.repository;

import com.cavedesvins.partnership.entity.PartnerContribution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerContributionRepository extends JpaRepository<PartnerContribution, Long> {
    Page<PartnerContribution> findByPartnerId(Long partnerId, Pageable pageable);
}
