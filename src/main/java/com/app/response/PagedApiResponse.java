package com.app.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import java.time.Instant;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PagedApiResponse<T> {

    private final boolean    success;
    private final int        status;
    private final String     message;
    private final List<T>    data;
    private final long       totalElements;
    private final int        totalPages;
    private final int        currentPage;
    private final int        pageSize;
    private final boolean    hasNext;
    private final boolean    hasPrevious;
    private final boolean    first;
    private final boolean    last;

    @Builder.Default
    private final Instant timestamp = Instant.now();

    public static <T> ResponseEntity<PagedApiResponse<T>> ok(Page<T> page) {
        return ok("Success", page);
    }

    public static <T> ResponseEntity<PagedApiResponse<T>> ok(String message, Page<T> page) {
        return ResponseEntity.ok(PagedApiResponse.<T>builder()
                .success(true).status(200).message(message)
                .data(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .first(page.isFirst())
                .last(page.isLast())
                .build());
    }
}