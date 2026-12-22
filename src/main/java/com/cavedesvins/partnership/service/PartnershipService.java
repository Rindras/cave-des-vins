package com.cavedesvins.partnership.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.partnership.dto.*;

import java.util.List;

public interface PartnershipService {
    List<PartnerResponse> findAllPartners();
    PartnerResponse createPartner(CreatePartnerRequest request);
    PartnerResponse addContribution(Long partnerId, CreateContributionRequest request);
    PageResponse<ProfitDistributionResponse> findDistributions(int page, int size);
    ProfitDistributionResponse prepareDistribution(PrepareProfitDistributionRequest request);
    ProfitDistributionResponse approveDistribution(Long id);
    ProfitDistributionResponse payDistribution(Long id);
}
