package com.jr.country_border_path.exception;

/** Thrown when the countries dataset cannot be downloaded or parsed. Maps to HTTP 502. */
public class CountriesImportException extends RuntimeException {

  public CountriesImportException(String message, Throwable cause) {
    super(message, cause);
  }
}
