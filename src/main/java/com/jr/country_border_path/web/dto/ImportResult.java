package com.jr.country_border_path.web.dto;

import java.time.Instant;

/** Response body for {@code POST /countries/import}. */
public record ImportResult(int importedCount, Instant importedAt) {}
