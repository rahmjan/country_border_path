package com.jr.country_border_path.web.dto;

import java.time.Instant;

/** Response body for {@code POST /countries/graph/rebuild}. */
public record GraphBuildResult(int nodeCount, int edgeCount, Instant builtAt) {}
