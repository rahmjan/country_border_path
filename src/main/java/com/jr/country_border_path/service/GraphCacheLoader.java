package com.jr.country_border_path.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Warms the in-memory graph from the persisted tables on startup, if a graph already exists. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GraphCacheLoader implements ApplicationRunner {

  private final GraphCache graphCache;

  @Override
  public void run(ApplicationArguments args) {
    try {
      graphCache.reloadFromDb();
    } catch (RuntimeException e) {
      // Non-fatal: the app can still serve /countries/import and /countries/graph/rebuild.
      log.warn("Could not warm graph cache on startup: {}", e.getMessage());
    }
  }
}
