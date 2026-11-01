/**
 * Error handling — custom exceptions and the global handler that turns them into
 * consistent HTTP responses.
 *
 * <p>This package is intentionally empty in the current skeleton. Centralizing
 * errors here keeps controllers and services from each inventing their own
 * response format.</p>
 *
 * <p><b>Expanding:</b> add domain exceptions the services can throw (e.g.
 * {@code NotFoundException}, {@code UnauthorizedException},
 * {@code ValidationException}, {@code ConflictException}), and a single
 * {@code @RestControllerAdvice} ({@code GlobalExceptionHandler}) that maps each to
 * an HTTP status and a small, uniform error body. Services throw these; the
 * handler decides the response — controllers stay clean.</p>
 */
package com.gorent.gorent.exception;
