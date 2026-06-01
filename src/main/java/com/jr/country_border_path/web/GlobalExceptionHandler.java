package com.jr.country_border_path.web;

import com.jr.country_border_path.exception.CountriesImportException;
import com.jr.country_border_path.exception.GraphNotReadyException;
import com.jr.country_border_path.exception.NoRouteException;
import com.jr.country_border_path.exception.UnknownCountryException;
import com.jr.country_border_path.web.dto.ErrorResponse;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /** No land route, or an unknown country code — HTTP 400 as required by the spec. */
  @ExceptionHandler({NoRouteException.class, UnknownCountryException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException e) {
    return build(HttpStatus.BAD_REQUEST, e.getMessage());
  }

  /** Graph not built yet — HTTP 409. */
  @ExceptionHandler(GraphNotReadyException.class)
  public ResponseEntity<ErrorResponse> handleNotReady(GraphNotReadyException e) {
    return build(HttpStatus.CONFLICT, e.getMessage());
  }

  /** Upstream dataset could not be fetched/parsed — HTTP 502. */
  @ExceptionHandler(CountriesImportException.class)
  public ResponseEntity<ErrorResponse> handleImport(CountriesImportException e) {
    log.error("Countries import failed", e);
    return build(HttpStatus.BAD_GATEWAY, e.getMessage());
  }

  private static ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
    return ResponseEntity.status(status)
        .body(new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message));
  }
}
