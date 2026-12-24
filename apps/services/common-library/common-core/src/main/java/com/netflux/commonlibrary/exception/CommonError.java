package com.netflux.commonlibrary.exception;

import org.springframework.http.HttpStatus;

public class CommonError implements ErrorSpec {

    @Override
    public String getCode() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCode'");
    }

    @Override
    public String getMessageKey() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getMessageKey'");
    }

    @Override
    public HttpStatus getHttpStatus() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getHttpStatus'");
    }

}
