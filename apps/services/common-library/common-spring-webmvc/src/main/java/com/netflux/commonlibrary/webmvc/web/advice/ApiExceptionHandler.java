package com.netflux.commonlibrary.webmvc.web.advice;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.netflux.commonlibrary.exception.BusinessException;
import com.netflux.commonlibrary.exception.ErrorCode;

/**
 * Global, cross-service exception translator. Every uncaught exception in any
 * service
 * is converted to the canonical {@link ProblemDetail} envelope so clients see one
 * shape.
 *
 * <h3>Why one handler per exception type instead of a generic mapper?</h3>
 * Each branch encodes a deliberate translation: which {@link ErrorCode}, whether to
 * surface
 * the original message (validation) or a canned one (auth), and whether to log at
 * WARN or ERROR.
 * A table-driven mapper hides those decisions and tends to drift.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
        if (ex.getStatus().is5xxServerError())
            log.error("{}", ex.getMessage(), ex);
        else
            log.warn("{}", ex.getMessage());
        return respond(ex.getStatus(), ex.getErrorCode(), ex.resolveMessage());
    }

    private ResponseEntity<ProblemDetail> respond(HttpStatus status, String code, String detail) {
        var pd = ProblemDetail.forStatusAndDetail(status, detail);
        enrich(pd, code);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(pd);
    }

    private void enrich(ProblemDetail pd, String code) {
        Map<String, Object> props = pd.getProperties();
        if (props == null || !props.containsKey("code")) {
            pd.setProperty("code", code != null ? code : "ERR-0" + pd.getStatus());
        }
    }
}
