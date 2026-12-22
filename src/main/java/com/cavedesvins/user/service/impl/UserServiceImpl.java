package com.cavedesvins.user.service.impl;

import com.cavedesvins.common.exception.ConflictException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.role.entity.Role;
import com.cavedesvins.role.repository.RoleRepository;
import com.cavedesvins.user.dto.*;
import com.cavedesvins.user.entity.User;
import com.cavedesvins.user.repository.UserRepository;
import com.cavedesvins.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResponse<UserResponse> findAll(int page, int size) {
        return PageResponse.from(
                userRepository.findAll(new PageParams(page, size).toPageable()).map(this::toResponse)
        );
    }

    @Override
    public UserResponse findById(Long id) {
        return toResponse(findUserById(id));
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("USERNAME_TAKEN", "Username already in use: " + request.username());
        }
        if (request.email() != null && userRepository.existsByEmail(request.email())) {
            throw new ConflictException("EMAIL_TAKEN", "Email already in use: " + request.email());
        }
        Set<Role> roles = request.roleNames() != null
                ? roleRepository.findByNameIn(request.roleNames())
                : Set.of();
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .employeeId(request.employeeId())
                .active(true)
                .roles(roles)
                .build();
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = findUserById(id);
        if (request.email() != null) user.setEmail(request.email());
        if (request.employeeId() != null) user.setEmployeeId(request.employeeId());
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long id, UpdateUserStatusRequest request) {
        User user = findUserById(id);
        user.setActive(request.active());
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateRoles(Long id, UpdateUserRolesRequest request) {
        User user = findUserById(id);
        Set<Role> roles = roleRepository.findByNameIn(request.roleNames());
        user.setRoles(roles);
        return toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return toResponse(findUserById(userId));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private UserResponse toResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.getEmployeeId(), user.isActive(), user.getLastLoginAt(),
                roleNames, user.getCreatedAt());
    }
}
