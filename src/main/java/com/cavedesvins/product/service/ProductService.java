package com.cavedesvins.product.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.product.dto.*;
import com.cavedesvins.product.entity.Product;

import java.util.List;

public interface ProductService {
    PageResponse<ProductResponse> findAll(int page, int size);
    ProductResponse findById(Long id);
    Product findEntityById(Long id);
    ProductResponse create(CreateProductRequest request);
    ProductResponse update(Long id, UpdateProductRequest request);
    ProductResponse updateStatus(Long id, UpdateProductStatusRequest request);
    List<ProductPriceHistoryResponse> getPriceHistory(Long id);
}
