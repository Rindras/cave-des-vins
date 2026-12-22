package com.cavedesvins.user.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.user.dto.*;

public interface UserService {
    PageResponse<UserResponse> findAll(int page, int size);
    UserResponse findById(Long id);
    UserResponse create(CreateUserRequest request);
    UserResponse update(Long id, UpdateUserRequest request);
    UserResponse updateStatus(Long id, UpdateUserStatusRequest request);
    UserResponse updateRoles(Long id, UpdateUserRolesRequest request);
    UserResponse getCurrentUser();
}
