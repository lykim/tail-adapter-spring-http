package com.platform.tail.adapter.http.spring.shared;

import com.platform.tail.core.organization.application.exception.InvalidParentOrganizationTypeException;
import com.platform.tail.core.organization.application.exception.OrganizationCodeAlreadyExistsException;
import com.platform.tail.core.organization.application.exception.OrganizationNotFoundException;
import com.platform.tail.core.shared.exception.AccessDeniedException;
import com.platform.tail.core.user.application.exception.InvalidCredentialsException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public final class GlobalExceptionHandler {

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiError> handle(AccessDeniedException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler(OrganizationNotFoundException.class)
  public ResponseEntity<ApiError> handle(OrganizationNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler(OrganizationCodeAlreadyExistsException.class)
  public ResponseEntity<ApiError> handle(OrganizationCodeAlreadyExistsException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler(InvalidParentOrganizationTypeException.class)
  public ResponseEntity<ApiError> handle(InvalidParentOrganizationTypeException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<ApiError> handle(InvalidCredentialsException ex) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiError> handle(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError(ex.getMessage()));
  }
}
