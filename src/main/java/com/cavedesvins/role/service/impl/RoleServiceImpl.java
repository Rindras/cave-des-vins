package com.cavedesvins.role.service.impl;

import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.role.dto.CreateRoleRequest;
import com.cavedesvins.role.dto.RoleResponse;
import com.cavedesvins.role.entity.Permission;
import com.cavedesvins.role.entity.Role;
import com.cavedesvins.role.repository.PermissionRepository;
import com.cavedesvins.role.repository.RoleRepository;
import com.cavedesvins.role.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public List<RoleResponse> findAll() {
        return roleRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RoleResponse findById(Long id) {
        return roleRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));
    }

    @Override
    @Transactional
    public RoleResponse create(CreateRoleRequest request) {
        Set<Permission> permissions = request.permissions() != null
                ? permissionRepository.findByNameIn(request.permissions())
                : Set.of();
        Role role = Role.builder()
                .name(request.name())
                .description(request.description())
                .permissions(permissions)
                .build();
        return toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role", id);
        }
        roleRepository.deleteById(id);
    }

    private RoleResponse toResponse(Role role) {
        Set<String> permNames = role.getPermissions().stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());
        return new RoleResponse(role.getId(), role.getName(), role.getDescription(),
                permNames, role.getCreatedAt());
    }
}
