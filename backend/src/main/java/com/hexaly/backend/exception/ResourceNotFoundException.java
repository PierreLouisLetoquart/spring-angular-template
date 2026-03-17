package com.hexaly.backend.exception;

/**
 * Thrown when a requested resource cannot be found. Mapped to HTTP 404 by {@link
 * GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

  public ResourceNotFoundException(String message) {
    super(message);
  }

  public ResourceNotFoundException(String resource, Object id) {
    super(String.format("%s not found with id: %s", resource, id));
  }
}
