package com.chinaconnect.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/** Tạo Pageable an toàn: giới hạn kích thước trang, chỉ cho sắp xếp theo cột được phép. */
public final class Pages {
    public static final int MAX_SIZE = 100;

    private Pages() {}

    public static Pageable of(int page, int size, String sort, Set<String> allowed, String fallback) {
        int p = Math.max(0, page);
        int s = Math.min(MAX_SIZE, Math.max(1, size));
        String field = fallback;
        Sort.Direction dir = Sort.Direction.DESC;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            if (allowed.contains(parts[0])) field = parts[0];
            if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1])) dir = Sort.Direction.ASC;
        }
        return PageRequest.of(p, s, Sort.by(dir, field).and(Sort.by(Sort.Direction.DESC, "id")));
    }
}
