package com.cavedesvins.auth.service;

import com.cavedesvins.auth.dto.LoginRequest;
import com.cavedesvins.auth.dto.LoginResponse;
import com.cavedesvins.auth.dto.RefreshTokenRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(RefreshTokenRequest request);
    void logout(Long userId);
}
