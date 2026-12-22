package com.cavedesvins.settings.service;

import com.cavedesvins.settings.dto.BusinessSettingResponse;
import com.cavedesvins.settings.dto.UpdateSettingRequest;

import java.util.List;

public interface SettingsService {
    List<BusinessSettingResponse> findAll();
    BusinessSettingResponse findByKey(String key);
    BusinessSettingResponse update(String key, UpdateSettingRequest request);
    String getValue(String key, String defaultValue);
}
