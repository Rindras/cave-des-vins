package com.cavedesvins.common.exception;

import org.springframework.http.HttpStatus;

public class InsufficientStockException extends BusinessException {

    private final Long productId;
    private final java.math.BigDecimal available;
    private final java.math.BigDecimal requested;

    public InsufficientStockException(Long productId, java.math.BigDecimal available, java.math.BigDecimal requested) {
        super("INSUFFICIENT_STOCK", "Insufficient stock for product id: " + productId
                + ". Available: " + available + ", requested: " + requested, HttpStatus.CONFLICT);
        this.productId = productId;
        this.available = available;
        this.requested = requested;
    }

    public Long getProductId() { return productId; }
    public java.math.BigDecimal getAvailable() { return available; }
    public java.math.BigDecimal getRequested() { return requested; }
}
