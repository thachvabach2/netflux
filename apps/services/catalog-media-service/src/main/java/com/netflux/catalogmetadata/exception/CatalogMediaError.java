package com.netflux.catalogmetadata.exception;

import org.springframework.http.HttpStatus;

import com.netflux.commonlibrary.exception.ErrorSpec;

import lombok.Getter;

@Getter
public enum CatalogMediaError implements ErrorSpec {

    // ---- Catalog Metadata domain ----
    CATALOG_TITLE_NOT_FOUND("CTLT-2001", "catalog.title.not.found", HttpStatus.NOT_FOUND);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;

    CatalogMediaError(String code, String messageKey, HttpStatus httpStatus) {
        this.code = code;
        this.messageKey = messageKey;
        this.httpStatus = httpStatus;
    }
}
