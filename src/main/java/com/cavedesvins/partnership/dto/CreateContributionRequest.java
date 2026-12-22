package com.cavedesvins.partnership.dto;

import com.cavedesvins.partnership.enums.ContributionType;
import com.cavedesvins.payment.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateContributionRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate contributionDate,
        @NotNull ContributionType contributionType,
        @NotNull PaymentMethod paymentMethod,
        String reference
) {}
