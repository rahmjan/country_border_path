package com.jr.country_border_path.exception;

/** Thrown when no land route exists between two countries. Maps to HTTP 400. */
public class NoRouteException extends RuntimeException {

  public NoRouteException(String origin, String destination) {
    super("No land route exists from " + origin + " to " + destination);
  }
}
