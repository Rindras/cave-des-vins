package com.cavedesvins.synchronization.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterDeviceRequest(@NotBlank String deviceUuid, String name) {}
