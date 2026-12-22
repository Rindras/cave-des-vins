package com.cavedesvins.role.service;

import com.cavedesvins.role.dto.CreateRoleRequest;
import com.cavedesvins.role.dto.RoleResponse;

import java.util.List;

public interface RoleService {
    List<RoleResponse> findAll();
    RoleResponse findById(Long id);
    RoleResponse create(CreateRoleRequest request);
    void delete(Long id);
}
