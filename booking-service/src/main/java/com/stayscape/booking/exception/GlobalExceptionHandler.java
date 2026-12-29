package com.stayscape.booking.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final String PROBLEM_BASE = "https://stayscape.dev/problems/";

  @ExceptionHandler(BookingNotFoundException.class)
  public ProblemDetail handleNotFound(
      BookingNotFoundException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.NOT_FOUND,
        "booking-not-found",
        "Booking Not Found",
        ex.getMessage(),
        "BOOKING_NOT_FOUND",
        request);
  }

  @ExceptionHandler(BookingConflictException.class)
  public ProblemDetail handleConflict(
      BookingConflictException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.CONFLICT,
        "booking-conflict",
        "Booking Conflict",
        ex.getMessage(),
        "BOOKING_CONFLICT",
        request);
  }

  @ExceptionHandler(InvalidBookingStateException.class)
  public ProblemDetail handleInvalidState(
      InvalidBookingStateException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.UNPROCESSABLE_ENTITY,
        "invalid-booking-state",
        "Invalid Booking State",
        ex.getMessage(),
        "INVALID_BOOKING_STATE",
        request);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.toMap(
                    FieldError::getField,
                    fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Invalid value",
                    (first, second) -> first));

    ProblemDetail problem =
        buildProblem(
            HttpStatus.BAD_REQUEST,
            "validation-error",
            "Validation Failed",
            "One or more request fields failed validation.",
            "VALIDATION_ERROR",
            request);
    problem.setProperty("errors", fieldErrors);
    return problem;
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  public ProblemDetail handleMissingHeader(
      MissingRequestHeaderException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.BAD_REQUEST,
        "missing-request-header",
        "Missing Required Header",
        "Required header '" + ex.getHeaderName() + "' is missing.",
        "MISSING_REQUEST_HEADER",
        request);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ProblemDetail handleUnreadableMessage(
      HttpMessageNotReadableException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.BAD_REQUEST,
        "malformed-request",
        "Malformed Request Body",
        "Request payload is invalid or contains unsupported date/enum values.",
        "MALFORMED_REQUEST",
        request);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ProblemDetail handleTypeMismatch(
      MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
    String detail =
        "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'.";
    return buildProblem(
        HttpStatus.BAD_REQUEST,
        "invalid-parameter",
        "Invalid Parameter",
        detail,
        "INVALID_PARAMETER",
        request);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail handleDataIntegrity(
      DataIntegrityViolationException ex, HttpServletRequest request) {
    return buildProblem(
        HttpStatus.CONFLICT,
        "data-integrity-conflict",
        "Data Integrity Conflict",
        "Request conflicts with an existing booking or idempotency record.",
        "DATA_INTEGRITY_CONFLICT",
        request);
  }

  private ProblemDetail buildProblem(
      HttpStatus status,
      String slug,
      String title,
      String detail,
      String errorCode,
      HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setType(URI.create(PROBLEM_BASE + slug));
    problem.setTitle(title);
    if (request != null && request.getRequestURI() != null && !request.getRequestURI().isBlank()) {
      problem.setInstance(URI.create(request.getRequestURI()));
    }
    problem.setProperty("errorCode", errorCode);
    problem.setProperty("timestamp", Instant.now());
    return problem;
  }
}
