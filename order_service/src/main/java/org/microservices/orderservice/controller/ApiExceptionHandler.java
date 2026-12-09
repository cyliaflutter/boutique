package org.microservices.orderservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    private ResponseEntity<Map<String, Object>> body(int status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "status", status,
                "message", message,
                "timestamp", LocalDateTime.now().toString()));
    }

    // errors thrown by OrderService
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException e) {
        return body(e.getStatusCode().value(), e.getReason() == null ? "" : e.getReason());
    }

    // bad JSON / wrong field types
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> badJson(HttpMessageNotReadableException e) {
        return body(400, "Request body is missing or invalid: it must be valid JSON where "
                + "customerId and productId are numbers and quantity is a whole number");
    }

    // /orders/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> badId(MethodArgumentTypeMismatchException e) {
        return body(400, "Invalid " + e.getName() + ": '" + e.getValue() + "' is not a valid number");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> badMethod(HttpRequestMethodNotSupportedException e) {
        return body(405, "Method " + e.getMethod() + " is not allowed on this endpoint");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> badContentType(HttpMediaTypeNotSupportedException e) {
        return body(415, "Unsupported Content-Type, send the request as application/json");
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Map<String, Object>> badAccept(HttpMediaTypeNotAcceptableException e) {
        return body(406, "This API only returns application/json");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> noRoute(NoResourceFoundException e) {
        return body(404, "Endpoint not found: /" + e.getResourcePath());
    }

    // GET /orders while MySQL is down, etc.
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> db(DataAccessException e) {
        log.error("database error", e);
        return body(503, "Database is unavailable, please try again later");
    }

    // anything unexpected: never leak a stack trace
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> other(Exception e) {
        log.error("unexpected error", e);
        return body(500, "Unexpected internal error, please contact support");
    }
}