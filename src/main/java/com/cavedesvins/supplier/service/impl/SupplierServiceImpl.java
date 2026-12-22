package com.cavedesvins.supplier.service.impl;

import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.supplier.dto.CreateSupplierRequest;
import com.cavedesvins.supplier.dto.SupplierResponse;
import com.cavedesvins.supplier.dto.UpdateSupplierRequest;
import com.cavedesvins.supplier.entity.Supplier;
import com.cavedesvins.supplier.repository.SupplierRepository;
import com.cavedesvins.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    public PageResponse<SupplierResponse> findAll(int page, int size) {
        return PageResponse.from(
                supplierRepository.findAll(new PageParams(page, size, "name", "asc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public SupplierResponse findById(Long id) {
        return toResponse(findSupplierById(id));
    }

    @Override
    @Transactional
    public SupplierResponse create(CreateSupplierRequest request) {
        Supplier supplier = Supplier.builder()
                .name(request.name())
                .contactPerson(request.contactPerson())
                .phone(request.phone())
                .email(request.email())
                .address(request.address())
                .notes(request.notes())
                .build();
        return toResponse(supplierRepository.save(supplier));
    }

    @Override
    @Transactional
    public SupplierResponse update(Long id, UpdateSupplierRequest request) {
        Supplier supplier = findSupplierById(id);
        if (request.name() != null) supplier.setName(request.name());
        if (request.contactPerson() != null) supplier.setContactPerson(request.contactPerson());
        if (request.phone() != null) supplier.setPhone(request.phone());
        if (request.email() != null) supplier.setEmail(request.email());
        if (request.address() != null) supplier.setAddress(request.address());
        if (request.notes() != null) supplier.setNotes(request.notes());
        if (request.active() != null) supplier.setActive(request.active());
        return toResponse(supplierRepository.save(supplier));
    }

    private Supplier findSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
    }

    private SupplierResponse toResponse(Supplier s) {
        return new SupplierResponse(s.getId(), s.getName(), s.getContactPerson(),
                s.getPhone(), s.getEmail(), s.getAddress(), s.getNotes(),
                s.isActive(), s.getCreatedAt());
    }
}
