package com.jr.country_border_path.web.dto;

import java.util.List;

/** Response body for {@code GET /routing/{origin}/{destination}}. */
public record RouteResponse(List<String> route) {}
