package com.cavedesvins.partnership.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.partnership.dto.*;
import com.cavedesvins.partnership.entity.*;
import com.cavedesvins.partnership.enums.DistributionStatus;
import com.cavedesvins.partnership.repository.*;
import com.cavedesvins.partnership.service.PartnershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartnershipServiceImpl implements PartnershipService {

    private final PartnerRepository partnerRepository;
    private final PartnerContributionRepository contributionRepository;
    private final ProfitDistributionRepository distributionRepository;

    @Override
    public List<PartnerResponse> findAllPartners() {
        return partnerRepository.findByActiveTrue().stream().map(this::toPartnerResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PartnerResponse createPartner(CreatePartnerRequest request) {
        Partner partner = Partner.builder()
                .name(request.name())
                .contactInformation(request.contactInformation())
                .ownershipPercentage(request.ownershipPercentage())
                .build();
        return toPartnerResponse(partnerRepository.save(partner));
    }

    @Override
    @Transactional
    public PartnerResponse addContribution(Long partnerId, CreateContributionRequest request) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner", partnerId));
        PartnerContribution contribution = PartnerContribution.builder()
                .partnerId(partnerId)
                .amount(request.amount())
                .contributionDate(request.contributionDate())
                .contributionType(request.contributionType())
                .paymentMethod(request.paymentMethod())
                .reference(request.reference())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();
        contributionRepository.save(contribution);
        return toPartnerResponse(partner);
    }

    @Override
    public PageResponse<ProfitDistributionResponse> findDistributions(int page, int size) {
        return PageResponse.from(
                distributionRepository.findAll(new PageParams(page, size, "periodStart", "desc").toPageable())
                        .map(this::toDistributionResponse)
        );
    }

    @Override
    @Transactional
    public ProfitDistributionResponse prepareDistribution(PrepareProfitDistributionRequest request) {
        BigDecimal distribPercent = BigDecimal.valueOf(100).subtract(request.reinvestmentPercentage());
        BigDecimal totalDistrib = request.netDistributableProfit()
                .multiply(distribPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal totalReinvest = request.netDistributableProfit().subtract(totalDistrib);

        ProfitDistribution distribution = ProfitDistribution.builder()
                .periodStart(request.periodStart())
                .periodEnd(request.periodEnd())
                .netDistributableProfit(request.netDistributableProfit())
                .reinvestmentPercentage(request.reinvestmentPercentage())
                .distributionPercentage(distribPercent)
                .totalReinvestment(totalReinvest)
                .totalDistribution(totalDistrib)
                .build();

        List<Partner> partners = partnerRepository.findByActiveTrue();
        List<ProfitDistributionItem> items = partners.stream().map(p -> {
            BigDecimal partnerAmount = totalDistrib
                    .multiply(p.getOwnershipPercentage()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            return ProfitDistributionItem.builder()
                    .distribution(distribution)
                    .partnerId(p.getId())
                    .ownershipPercentage(p.getOwnershipPercentage())
                    .amount(partnerAmount)
                    .build();
        }).collect(Collectors.toList());
        distribution.setItems(items);

        return toDistributionResponse(distributionRepository.save(distribution));
    }

    @Override
    @Transactional
    public ProfitDistributionResponse approveDistribution(Long id) {
        ProfitDistribution dist = findDistributionById(id);
        if (dist.getStatus() != DistributionStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only DRAFT distributions can be approved", HttpStatus.CONFLICT);
        }
        dist.setStatus(DistributionStatus.APPROVED);
        dist.setApprovedBy(SecurityUtils.getCurrentUserId());
        dist.setApprovedAt(LocalDateTime.now());
        return toDistributionResponse(distributionRepository.save(dist));
    }

    @Override
    @Transactional
    public ProfitDistributionResponse payDistribution(Long id) {
        ProfitDistribution dist = findDistributionById(id);
        if (dist.getStatus() != DistributionStatus.APPROVED) {
            throw new BusinessException("INVALID_STATUS", "Only APPROVED distributions can be paid", HttpStatus.CONFLICT);
        }
        dist.setStatus(DistributionStatus.PAID);
        return toDistributionResponse(distributionRepository.save(dist));
    }

    private ProfitDistribution findDistributionById(Long id) {
        return distributionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProfitDistribution", id));
    }

    private PartnerResponse toPartnerResponse(Partner p) {
        return new PartnerResponse(p.getId(), p.getName(), p.getContactInformation(),
                p.getOwnershipPercentage(), p.isActive());
    }

    private ProfitDistributionResponse toDistributionResponse(ProfitDistribution d) {
        List<DistributionItemResponse> items = d.getItems().stream()
                .map(i -> new DistributionItemResponse(i.getPartnerId(), i.getOwnershipPercentage(), i.getAmount()))
                .collect(Collectors.toList());
        return new ProfitDistributionResponse(d.getId(), d.getPeriodStart(), d.getPeriodEnd(),
                d.getNetDistributableProfit(), d.getReinvestmentPercentage(), d.getDistributionPercentage(),
                d.getTotalReinvestment(), d.getTotalDistribution(), d.getStatus(),
                d.getApprovedBy(), d.getApprovedAt(), items);
    }
}
