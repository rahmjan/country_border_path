package com.jr.country_border_path.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Application-specific configuration, bound from the {@code app.*} namespace. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Countries countries) {

  public record Countries(String dataUrl) {}
}
