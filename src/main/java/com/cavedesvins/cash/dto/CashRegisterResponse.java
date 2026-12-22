package com.cavedesvins.cash.dto;

import com.cavedesvins.cash.enums.CashRegisterType;

public record CashRegisterResponse(Long id, String name, CashRegisterType registerType, boolean active) {}
