package com.cavedesvins.common.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public record PageParams(int page, int size, String sortBy, String sortDir) {

    public PageParams {
        if (page < 0) page = 0;
        if (size < 1) size = 20;
        if (size > 200) size = 200;
        if (sortBy == null) sortBy = "id";
        if (sortDir == null) sortDir = "desc";
    }

    public PageParams(int page, int size) {
        this(page, size, "id", "desc");
    }

    public Pageable toPageable() {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
