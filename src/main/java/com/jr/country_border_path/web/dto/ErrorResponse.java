package com.jr.country_border_path.web.dto;

import java.time.Instant;

/**
 * Standard error body returned by {@link com.jr.country_border_path.web.GlobalExceptionHandler}.
 */
public record ErrorResponse(Instant timestamp, int status, String error, String message) {}
