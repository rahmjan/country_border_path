package com.jr.country_border_path.exception;

/** Thrown when a requested country code is not present in the active graph. Maps to HTTP 400. */
public class UnknownCountryException extends RuntimeException {

  public UnknownCountryException(String code) {
    super("Unknown country code: " + code);
  }
}
