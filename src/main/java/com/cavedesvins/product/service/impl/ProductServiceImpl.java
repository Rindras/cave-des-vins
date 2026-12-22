package com.cavedesvins.product.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ConflictException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.product.dto.*;
import com.cavedesvins.product.entity.Product;
import com.cavedesvins.product.entity.ProductPriceHistory;
import com.cavedesvins.product.repository.ProductPriceHistoryRepository;
import com.cavedesvins.product.repository.ProductRepository;
import com.cavedesvins.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductPriceHistoryRepository priceHistoryRepository;

    @Override
    public PageResponse<ProductResponse> findAll(int page, int size) {
        return PageResponse.from(
                productRepository.findAll(new PageParams(page, size, "name", "asc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public ProductResponse findById(Long id) {
        return toResponse(findProductById(id));
    }

    @Override
    public Product findEntityById(Long id) {
        return findProductById(id);
    }

    @Override
    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new ConflictException("SKU_TAKEN", "SKU already in use: " + request.sku());
        }
        if (request.barcode() != null && productRepository.existsByBarcode(request.barcode())) {
            throw new ConflictException("BARCODE_TAKEN", "Barcode already in use: " + request.barcode());
        }
        Product product = Product.builder()
                .sku(request.sku())
                .barcode(request.barcode())
                .name(request.name())
                .description(request.description())
                .categoryId(request.categoryId())
                .purchasePrice(request.purchasePrice())
                .sellingPrice(request.sellingPrice())
                .unit(request.unit())
                .minimumStock(request.minimumStock() != null ? request.minimumStock() : java.math.BigDecimal.ZERO)
                .build();
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findProductById(id);
        boolean priceChanged = false;
        ProductPriceHistory history = ProductPriceHistory.builder()
                .productId(id)
                .previousPurchasePrice(product.getPurchasePrice())
                .previousSellingPrice(product.getSellingPrice())
                .changedBy(SecurityUtils.getCurrentUserId())
                .changedAt(LocalDateTime.now())
                .reason(request.priceChangeReason())
                .build();

        if (request.barcode() != null) product.setBarcode(request.barcode());
        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.categoryId() != null) product.setCategoryId(request.categoryId());
        if (request.unit() != null) product.setUnit(request.unit());
        if (request.minimumStock() != null) product.setMinimumStock(request.minimumStock());

        if (request.purchasePrice() != null && !request.purchasePrice().equals(product.getPurchasePrice())) {
            history.setNewPurchasePrice(request.purchasePrice());
            product.setPurchasePrice(request.purchasePrice());
            priceChanged = true;
        }
        if (request.sellingPrice() != null && !request.sellingPrice().equals(product.getSellingPrice())) {
            history.setNewSellingPrice(request.sellingPrice());
            product.setSellingPrice(request.sellingPrice());
            priceChanged = true;
        }

        if (priceChanged) {
            if (history.getNewPurchasePrice() == null) history.setNewPurchasePrice(product.getPurchasePrice());
            if (history.getNewSellingPrice() == null) history.setNewSellingPrice(product.getSellingPrice());
            priceHistoryRepository.save(history);
        }

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateStatus(Long id, UpdateProductStatusRequest request) {
        Product product = findProductById(id);
        product.setActive(request.active());
        return toResponse(productRepository.save(product));
    }

    @Override
    public List<ProductPriceHistoryResponse> getPriceHistory(Long id) {
        if (!productRepository.existsById(id)) throw new ResourceNotFoundException("Product", id);
        return priceHistoryRepository.findByProductIdOrderByChangedAtDesc(id).stream()
                .map(this::toHistoryResponse)
                .collect(Collectors.toList());
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    private ProductResponse toResponse(Product p) {
        BigDecimal purchasePrice = SecurityUtils.hasAuthority("FINANCIAL_REPORT_READ")
                ? p.getPurchasePrice() : null;
        return new ProductResponse(p.getId(), p.getSku(), p.getBarcode(), p.getName(),
                p.getDescription(), p.getCategoryId(), purchasePrice, p.getSellingPrice(),
                p.getUnit(), p.getMinimumStock(), p.isActive(), p.getVersion(),
                p.getCreatedAt(), p.getUpdatedAt());
    }

    private ProductPriceHistoryResponse toHistoryResponse(ProductPriceHistory h) {
        return new ProductPriceHistoryResponse(h.getId(), h.getProductId(),
                h.getPreviousPurchasePrice(), h.getNewPurchasePrice(),
                h.getPreviousSellingPrice(), h.getNewSellingPrice(),
                h.getChangedBy(), h.getChangedAt(), h.getReason());
    }
}
