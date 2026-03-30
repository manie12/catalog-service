// ========================================
// 1) TicketException
// ========================================
package io.catalog.catalog.exception;

import io.catalog.catalog.datatype.CatalogErrorType;
import lombok.Data;

/**
 * A lightweight business exception that carries TicketErrorType (+ optional data).
 * This allows GlobalExceptionHandler to return the exact business code instead of VALIDATION_ERROR.
 */
@Data
public class CatalogException extends RuntimeException {

    private final CatalogErrorType errorType;
    private final Object data; // optional (may be null)

    public CatalogException(CatalogErrorType errorType) {
        this(errorType, null, null);
    }

    public CatalogException(CatalogErrorType errorType, Object data) {
        this(errorType, data, null);
    }

    public CatalogException(CatalogErrorType errorType, Object data, Throwable cause) {
        super(errorType != null ? errorType.getStatusMessage() : "Ticket error", cause);
        this.errorType = errorType;
        this.data = data;
    }

    // Convenience factories (optional)
    public static CatalogException of(CatalogErrorType type) {
        return new CatalogException(type);
    }

    public static CatalogException of(CatalogErrorType type, Object data) {
        return new CatalogException(type, data);
    }
}