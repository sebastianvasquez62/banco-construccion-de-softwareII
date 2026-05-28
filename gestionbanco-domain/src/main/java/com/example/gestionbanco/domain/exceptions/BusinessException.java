package com.example.gestionbanco.domain.exceptions;

/**
 * Excepción de negocio.
 *
 * Se lanza cuando una regla de negocio (RN-XX) se viola durante la ejecución
 * de un caso de uso. Es una RuntimeException para no obligar al try/catch
 * en cada llamada, pero los controladores deben manejarla y devolver
 * un código HTTP adecuado (400 Bad Request o 409 Conflict).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
