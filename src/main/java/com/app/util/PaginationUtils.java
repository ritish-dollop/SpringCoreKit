package com.app.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.springframework.data.domain.Sort.Direction.ASC;
import static org.springframework.data.domain.Sort.Direction.DESC;

public final class PaginationUtils {
    public static final int DEFAULT_PAGE = 0, DEFAULT_SIZE = 20, MAX_SIZE = 100;

    private PaginationUtils() {}

    public static Pageable of(Integer page, Integer size, String sortBy, String dir) {
        int p = (page == null || page < 0) ? DEFAULT_PAGE : page;
        int s = (size == null || size <= 0) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        if (sortBy == null || sortBy.isBlank()) return PageRequest.of(p, s);
        Sort.Direction d = "desc".equalsIgnoreCase(dir) ? DESC : ASC;
        return PageRequest.of(p, s, Sort.by(d, sortBy));
    }

    public static Pageable ofSortedAsc(int page, int size, String sortBy)  { return of(page,size,sortBy,"asc"); }
    public static Pageable ofSortedDesc(int page, int size, String sortBy) { return of(page,size,sortBy,"desc"); }
}