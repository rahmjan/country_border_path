package com.jr.country_border_path.exception;

/**
 * Thrown when a routing request arrives before the search graph has been built. Maps to HTTP 409.
 */
public class GraphNotReadyException extends RuntimeException {

  public GraphNotReadyException() {
    super(
        "Search graph is not ready. Call POST /countries/import then POST /countries/graph/rebuild first.");
  }
}
