package com.netflux.commonlibrary.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

import lombok.Getter;

@Getter
public class DownstreamException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;
    private final String detail;

    public DownstreamException(HttpStatus status, String errorCode, String detail) {
        super("Downstream " + status.value() + " " + errorCode);
        this.status = status;
        this.errorCode = errorCode;
        this.detail = detail;
    }

    public static DownstreamException from(HttpStatusCode status, ProblemDetail pd) {
        Object code = pd != null && pd.getProperties() != null ? pd.getProperties().get("code") : null;
        return new DownstreamException(
                HttpStatus.valueOf(status.value()),
                code != null ? code.toString() : "ERR-0" + status.value(),
                pd != null ? pd.getDetail() : null);
    }
}
