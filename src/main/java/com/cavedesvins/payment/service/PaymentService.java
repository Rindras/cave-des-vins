package com.cavedesvins.payment.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.payment.dto.CreatePaymentRequest;
import com.cavedesvins.payment.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PageResponse<PaymentResponse> findAll(int page, int size);
    PaymentResponse findById(Long id);
    List<PaymentResponse> findBySaleId(Long saleId);
    PaymentResponse create(CreatePaymentRequest request);
}
