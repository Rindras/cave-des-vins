package com.cavedesvins.payment.service.impl;

import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.cash.enums.TransactionType;
import com.cavedesvins.cash.service.CashService;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.payment.dto.CreatePaymentRequest;
import com.cavedesvins.payment.dto.PaymentResponse;
import com.cavedesvins.payment.entity.Payment;
import com.cavedesvins.payment.enums.PaymentMethod;
import com.cavedesvins.payment.repository.PaymentRepository;
import com.cavedesvins.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CashService cashService;
    private final AuditService auditService;

    @Override
    public PageResponse<PaymentResponse> findAll(int page, int size) {
        return PageResponse.from(
                paymentRepository.findAll(new PageParams(page, size, "paymentDate", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public PaymentResponse findById(Long id) {
        return paymentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));
    }

    @Override
    public List<PaymentResponse> findBySaleId(Long saleId) {
        return paymentRepository.findBySaleId(saleId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        Payment payment = Payment.builder()
                .saleId(request.saleId())
                .paymentMethod(request.paymentMethod())
                .amount(request.amount())
                .paymentDate(request.paymentDate() != null ? request.paymentDate() : LocalDateTime.now())
                .reference(request.reference())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();
        Payment saved = paymentRepository.save(payment);
        if (request.paymentMethod() == PaymentMethod.CASH) {
            cashService.recordTransaction(TransactionType.SALE_INCOME,
                    request.amount(), "PAYMENT", saved.getId(),
                    "Sale payment", saved.getCreatedBy());
        }
        auditService.log(AuditAction.PAYMENT_RECORDED, "Payment", saved.getId(),
                "Payment of " + saved.getAmount() + " recorded for sale #" + saved.getSaleId(),
                saved.getCreatedBy());
        return toResponse(saved);
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getSaleId(), p.getPaymentMethod(),
                p.getAmount(), p.getPaymentDate(), p.getReference(), p.getStatus(),
                p.getCreatedBy(), p.getCreatedAt());
    }
}
