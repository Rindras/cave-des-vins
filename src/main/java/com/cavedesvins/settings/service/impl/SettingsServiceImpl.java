package com.cavedesvins.settings.service.impl;

import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.settings.dto.BusinessSettingResponse;
import com.cavedesvins.settings.dto.UpdateSettingRequest;
import com.cavedesvins.settings.entity.BusinessSetting;
import com.cavedesvins.settings.repository.BusinessSettingRepository;
import com.cavedesvins.settings.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SettingsServiceImpl implements SettingsService {

    private final BusinessSettingRepository settingRepository;

    @Override
    public List<BusinessSettingResponse> findAll() {
        return settingRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public BusinessSettingResponse findByKey(String key) {
        return settingRepository.findBySettingKey(key)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("BusinessSetting", "key", key));
    }

    @Override
    @Transactional
    public BusinessSettingResponse update(String key, UpdateSettingRequest request) {
        BusinessSetting setting = settingRepository.findBySettingKey(key)
                .orElseGet(() -> BusinessSetting.builder().settingKey(key).build());
        setting.setSettingValue(request.value());
        return toResponse(settingRepository.save(setting));
    }

    @Override
    public String getValue(String key, String defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(BusinessSetting::getSettingValue)
                .orElse(defaultValue);
    }

    private BusinessSettingResponse toResponse(BusinessSetting s) {
        return new BusinessSettingResponse(s.getId(), s.getSettingKey(), s.getSettingValue(), s.getDescription());
    }
}
