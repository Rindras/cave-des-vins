package com.cavedesvins.partnership.dto;

import java.math.BigDecimal;

public record PartnerResponse(Long id, String name, String contactInformation, BigDecimal ownershipPercentage, boolean active) {}
