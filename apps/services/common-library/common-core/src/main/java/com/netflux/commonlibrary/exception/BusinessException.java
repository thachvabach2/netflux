package com.netflux.commonlibrary.exception;

import org.springframework.http.HttpStatus;

import com.netflux.commonlibrary.i18n.Messages;

import lombok.Getter;

/**
 * Single business-level exception thrown by services. Carries:
 * <ul>
 * <li>{@link ErrorCode} — machine-readable code + HTTP status</li>
 * <li>Resolved, locale-aware message (computed eagerly at throw site)</li>
 * </ul>
 *
 * <h3>Throw sites — pick the smallest API that fits</h3>
 * 
 * <pre>{@code
 * throw BusinessException.of(ErrorCode.PRODUCT_NOT_FOUND); // canonical
 * throw BusinessException.of(ErrorCode.AUTH_USERNAME_EXISTS, "alice"); // with i18n args
 * throw BusinessException.notFound("auth.user.not.found.with.username", "x"); // ad-hoc + status
 * }</pre>
 *
 * <p>
 * We <strong>do not</strong> wrap an arbitrary message + arbitrary status in a
 * no-code
 * constructor — every error must map to an {@link ErrorCode} so dashboards stay
 * consistent.
 * </p>
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorSpec error;
    private final String messageKey;
    private final transient Object[] args;

    private BusinessException(ErrorSpec error, String messageKey, Object[] args) {
        super(error.getCode() + " [" + messageKey + "]");
        this.error = error;
        this.messageKey = messageKey;
        this.args = args;
    }

    public static BusinessException of(ErrorSpec error, Object... args) {
        return new BusinessException(error, error.getMessageKey(), args);
    }

    /** Một ErrorSpec, nhiều câu thông báo tùy ngữ cảnh. */
    public static BusinessException ofKey(ErrorSpec error, String messageKey, Object... args) {
        return new BusinessException(error, messageKey, args);
    }

    public BusinessException withCause(Throwable cause) {
        initCause(cause);
        return this;
    }

    public HttpStatus getStatus() {
        return error.getHttpStatus();
    }

    public String getErrorCode() {
        return error.getCode();
    }

    /** Chỉ gọi ở tầng trình bày (advice), nơi có locale của request. */
    public String resolveMessage() {
        return Messages.get(messageKey, args);
    }
}
