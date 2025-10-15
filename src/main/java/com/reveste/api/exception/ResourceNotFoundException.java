package com.reveste.api.exception;

/**
 * Exceção para recursos não encontrados.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por representar recursos não encontrados
 * - Open/Closed: Extensível através de herança
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

