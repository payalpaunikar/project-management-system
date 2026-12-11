package com.projectmanagement.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String entity, Long id) {
        super(HttpStatus.NOT_FOUND, entity + " not found with id: " + id);
    }
}

