package com.example.Bookhub_EP3.config;

/** Se lanza cuando un recurso solicitado no existe (se traduce a HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
