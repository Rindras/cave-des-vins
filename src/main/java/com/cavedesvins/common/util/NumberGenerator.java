package com.cavedesvins.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public final class NumberGenerator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy");
    private static final AtomicLong sequence = new AtomicLong(System.currentTimeMillis() % 100000);

    private NumberGenerator() {}

    public static String generateSaleNumber() {
        return "SALE-" + LocalDate.now().format(DATE_FMT) + "-" + String.format("%06d", sequence.incrementAndGet());
    }

    public static String generatePurchaseOrderNumber() {
        return "PO-" + LocalDate.now().format(DATE_FMT) + "-" + String.format("%06d", sequence.incrementAndGet());
    }

    public static String generateExpenseNumber() {
        return "EXP-" + LocalDate.now().format(DATE_FMT) + "-" + String.format("%06d", sequence.incrementAndGet());
    }

    public static String generateInventoryNumber() {
        return "INV-" + LocalDate.now().format(DATE_FMT) + "-" + String.format("%06d", sequence.incrementAndGet());
    }
}
