package com.adityaraj.distributed_lovable.common_lib.error;


import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ApiError(
        String message,
        HttpStatus status,
        Instant timestamp,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<ApiFieldError> fieldErrors
) {
    public record ApiFieldError(
            String field,
            String message
    ) {
    }
    public ApiError(String message, HttpStatus status) {
        this(message, status, Instant.now(), null);
    }

    public ApiError(String message, HttpStatus status, List<ApiFieldError> fieldErrors) {
        this(message, status, Instant.now(), fieldErrors);
    }
}


