package com.cavedesvins.auth.service.impl;

import com.cavedesvins.auth.dto.LoginRequest;
import com.cavedesvins.auth.dto.LoginResponse;
import com.cavedesvins.auth.dto.RefreshTokenRequest;
import com.cavedesvins.auth.entity.RefreshToken;
import com.cavedesvins.auth.repository.RefreshTokenRepository;
import com.cavedesvins.auth.service.AuthService;
import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.security.JwtProperties;
import com.cavedesvins.security.JwtTokenProvider;
import com.cavedesvins.security.UserPrincipal;
import com.cavedesvins.user.entity.User;
import com.cavedesvins.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();

        userRepository.findById(principal.getId()).ifPresent(u -> {
            u.setLastLoginAt(LocalDateTime.now());
            userRepository.save(u);
        });

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = generateAndSaveRefreshToken(principal.getId());
        Set<String> permissions = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return new LoginResponse(accessToken, refreshToken,
                jwtProperties.getAccessTokenExpirationMs() / 1000,
                principal.getId(), principal.getUsername(), permissions);
    }

    @Override
    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("INVALID_TOKEN", "Refresh token not found", HttpStatus.UNAUTHORIZED));

        if (!stored.isValid()) {
            throw new BusinessException("TOKEN_EXPIRED", "Refresh token expired or revoked", HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.UNAUTHORIZED));

        if (!user.isActive()) {
            throw new BusinessException("USER_DEACTIVATED", "Account is deactivated", HttpStatus.UNAUTHORIZED);
        }

        stored.setRevokedAt(Instant.now());
        refreshTokenRepository.save(stored);

        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String newRefreshToken = generateAndSaveRefreshToken(user.getId());
        Set<String> permissions = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return new LoginResponse(accessToken, newRefreshToken,
                jwtProperties.getAccessTokenExpirationMs() / 1000,
                principal.getId(), principal.getUsername(), permissions);
    }

    @Override
    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private String generateAndSaveRefreshToken(Long userId) {
        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userId(userId)
                .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshTokenExpirationMs()))
                .build();
        return refreshTokenRepository.save(token).getToken();
    }
}
