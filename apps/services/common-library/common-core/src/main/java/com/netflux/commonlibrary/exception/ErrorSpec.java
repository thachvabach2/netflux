package com.netflux.commonlibrary.exception;

import org.springframework.http.HttpStatus;

public interface ErrorSpec {

    String getCode();

    String getMessageKey();

    HttpStatus getHttpStatus();
}