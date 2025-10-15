package com.reveste.api.exception;

/**
 * Exceção para erros de regra de negócio.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por representar erros de negócio
 * - Open/Closed: Extensível através de herança
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}

