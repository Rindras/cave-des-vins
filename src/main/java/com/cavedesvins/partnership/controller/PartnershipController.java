package com.cavedesvins.partnership.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.partnership.dto.*;
import com.cavedesvins.partnership.service.PartnershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Partnership", description = "Partner and profit distribution management")
@RequiredArgsConstructor
public class PartnershipController {

    private final PartnershipService partnershipService;

    @GetMapping("/partners")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "List partners")
    public ResponseEntity<ApiResponse<List<PartnerResponse>>> findAllPartners() {
        return ResponseEntity.ok(ApiResponse.success(partnershipService.findAllPartners()));
    }

    @PostMapping("/partners")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    public ResponseEntity<ApiResponse<PartnerResponse>> createPartner(@Valid @RequestBody CreatePartnerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(partnershipService.createPartner(request)));
    }

    @PostMapping("/partners/{id}/contributions")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "Register partner contribution")
    public ResponseEntity<ApiResponse<PartnerResponse>> addContribution(@PathVariable Long id,
                                                                        @Valid @RequestBody CreateContributionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(partnershipService.addContribution(id, request)));
    }

    @GetMapping("/profit-distributions")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "Distribution history")
    public ResponseEntity<ApiResponse<PageResponse<ProfitDistributionResponse>>> findDistributions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(partnershipService.findDistributions(page, size)));
    }

    @PostMapping("/profit-distributions")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "Prepare distribution")
    public ResponseEntity<ApiResponse<ProfitDistributionResponse>> prepare(@Valid @RequestBody PrepareProfitDistributionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(partnershipService.prepareDistribution(request)));
    }

    @PostMapping("/profit-distributions/{id}/approve")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "Approve distribution")
    public ResponseEntity<ApiResponse<ProfitDistributionResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(partnershipService.approveDistribution(id)));
    }

    @PostMapping("/profit-distributions/{id}/pay")
    @PreAuthorize("hasAuthority('PARTNERSHIP_MANAGE')")
    @Operation(summary = "Execute distribution")
    public ResponseEntity<ApiResponse<ProfitDistributionResponse>> pay(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(partnershipService.payDistribution(id)));
    }
}
