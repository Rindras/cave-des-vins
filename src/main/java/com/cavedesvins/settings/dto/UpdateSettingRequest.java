package com.cavedesvins.settings.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateSettingRequest(@NotNull String value) {}
