package io.catalog.catalog.exception;

import io.catalog.catalog.datatype.CatalogErrorType;
import lombok.Getter;

/**
 * Lightweight business exception carrying CatalogErrorType (+ optional data).
 * Allows GlobalExceptionHandler to return the exact business code/message.
 */
@Getter
public class CatalogException extends RuntimeException {

    private final CatalogErrorType errorType;
    private final Object data;

    public CatalogException(CatalogErrorType errorType) {
        this(errorType, null, null);
    }

    public CatalogException(CatalogErrorType errorType, Object data) {
        this(errorType, data, null);
    }

    public CatalogException(CatalogErrorType errorType, Object data, Throwable cause) {
        super(errorType != null ? errorType.getStatusMessage() : "Catalog error", cause);
        this.errorType = errorType;
        this.data = data;
    }

    public static CatalogException of(CatalogErrorType type) {
        return new CatalogException(type);
    }

    public static CatalogException of(CatalogErrorType type, Object data) {
        return new CatalogException(type, data);
    }
}