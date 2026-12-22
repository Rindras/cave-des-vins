package com.cavedesvins.partnership.dto;

import java.math.BigDecimal;

public record DistributionItemResponse(Long partnerId, BigDecimal ownershipPercentage, BigDecimal amount) {}
