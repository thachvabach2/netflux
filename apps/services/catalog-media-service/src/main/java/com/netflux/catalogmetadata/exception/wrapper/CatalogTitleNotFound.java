package com.netflux.catalogmetadata.exception.wrapper;

public class CatalogTitleNotFound extends RuntimeException {

    public CatalogTitleNotFound() {
        super();
    }

    public CatalogTitleNotFound(String message, Throwable cause) {
        super(message, cause);
    }

    public CatalogTitleNotFound(String message) {
        super(message);
    }

    public CatalogTitleNotFound(Throwable cause) {
        super(cause);
    }

}
