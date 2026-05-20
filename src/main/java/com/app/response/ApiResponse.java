package com.app.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.Instant;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean      success;
    private final int          status;
    private final String       message;
    private final T            data;
    private final List<String> errors;

    @Builder.Default
    private final Instant timestamp = Instant.now();

    // ── 2xx ──────────────────────────────────────────────────────────────────
    public static <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ok("Success", data);
    }
    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(wrap(true, HttpStatus.OK, message, data, null));
    }
    public static <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity.status(201)
                .body(wrap(true, HttpStatus.CREATED, "Created successfully", data, null));
    }
    public static ResponseEntity<ApiResponse<Void>> noContent() {
        return ResponseEntity.status(204)
                .body(wrap(true, HttpStatus.NO_CONTENT, "No content", null, null));
    }

    // ── 4xx ──────────────────────────────────────────────────────────────────
    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String msg) {
        return badRequest(msg, null);
    }
    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String msg, List<String> errors) {
        return ResponseEntity.badRequest()
                .body(wrap(false, HttpStatus.BAD_REQUEST, msg, null, errors));
    }
    public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String msg) {
        return ResponseEntity.status(401)
                .body(wrap(false, HttpStatus.UNAUTHORIZED, msg, null, null));
    }
    public static <T> ResponseEntity<ApiResponse<T>> forbidden(String msg) {
        return ResponseEntity.status(403)
                .body(wrap(false, HttpStatus.FORBIDDEN, msg, null, null));
    }
    public static <T> ResponseEntity<ApiResponse<T>> notFound(String msg) {
        return ResponseEntity.status(404)
                .body(wrap(false, HttpStatus.NOT_FOUND, msg, null, null));
    }
    public static <T> ResponseEntity<ApiResponse<T>> conflict(String msg) {
        return ResponseEntity.status(409)
                .body(wrap(false, HttpStatus.CONFLICT, msg, null, null));
    }

    // ── 5xx ──────────────────────────────────────────────────────────────────
    public static <T> ResponseEntity<ApiResponse<T>> internalError(String msg) {
        return ResponseEntity.status(500)
                .body(wrap(false, HttpStatus.INTERNAL_SERVER_ERROR, msg, null, null));
    }

    // ── Generic ───────────────────────────────────────────────────────────────
    public static <T> ResponseEntity<ApiResponse<T>> of(HttpStatus status, String msg, T data) {
        return ResponseEntity.status(status)
                .body(wrap(status.is2xxSuccessful(), status, msg, data, null));
    }

    private static <T> ApiResponse<T> wrap(boolean success, HttpStatus status,
                                            String message, T data, List<String> errors) {
        return ApiResponse.<T>builder()
                .success(success).status(status.value())
                .message(message).data(data).errors(errors)
                .build();
    }
}