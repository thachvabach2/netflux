package com.netflux.commonlibrary.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * Centralized error catalog. Each entry is the contract between services and
 * clients:
 * a stable machine-readable {@code code}, an i18n message key, and the HTTP status
 * to return.
 *
 * <p>
 * Why an enum: gives compile-time exhaustiveness checks at every {@code switch} site
 * and prevents typos in {@code code} / {@code messageKey} drift.
 * </p>
 */
@Getter
public enum ErrorCode {

    // ---- Generic ----
    BAD_REQUEST("ERR-0400", "error.bad.request", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED("ERR-0401", "error.unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("ERR-0403", "error.forbidden", HttpStatus.FORBIDDEN),
    NOT_FOUND("ERR-0404", "error.not.found", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED("ERR-0405", "error.method.not.allowed", HttpStatus.METHOD_NOT_ALLOWED),
    NOT_ACCEPTABLE("ERR-0406", "error.not.acceptable", HttpStatus.NOT_ACCEPTABLE),
    CONFLICT("ERR-0409", "error.conflict", HttpStatus.CONFLICT),
    UNSUPPORTED_MEDIA_TYPE("ERR-0415", "error.unsupported.media.type", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    UNPROCESSABLE_CONTENT("ERR-0422", "error.unprocessable.content", HttpStatus.UNPROCESSABLE_CONTENT),
    VALIDATION_FAILED("ERR-0422-V", "error.validation.failed", HttpStatus.UNPROCESSABLE_CONTENT),
    TOO_MANY_REQUESTS("ERR-0429", "error.too.many.requests", HttpStatus.TOO_MANY_REQUESTS),
    CONTENT_TOO_LARGE("ERR-0413", "error.content.too.large", HttpStatus.CONTENT_TOO_LARGE),
    INTERNAL_SERVER_ERROR("ERR-0500", "error.internal.server", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE("ERR-0503", "error.service.unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    GATEWAY_TIMEOUT("ERR-0504", "error.gateway.timeout", HttpStatus.GATEWAY_TIMEOUT),
    ACCESS_DENIED("ERR-0403-A", "access.denied", HttpStatus.FORBIDDEN),

    // ---- Payment domain ----
    PAYMENT_FAILED("PAY-5001", "payment.failed", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_FOUND("PAY-5002", "payment.not.found", HttpStatus.NOT_FOUND);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String messageKey, HttpStatus httpStatus) {
        this.code = code;
        this.messageKey = messageKey;
        this.httpStatus = httpStatus;
    }
}
