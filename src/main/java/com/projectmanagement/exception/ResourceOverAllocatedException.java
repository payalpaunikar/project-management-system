package com.projectmanagement.exception;

import org.springframework.http.HttpStatus;

public class ResourceOverAllocatedException extends ApiException {
    public ResourceOverAllocatedException(String resourceName, String projectName, int max) {
        super(HttpStatus.UNPROCESSABLE_ENTITY,
                "Resource '" + resourceName + "' is over-allocated: already assigned to " + max
                        + " active tasks in project '" + projectName + "' (maximum allowed: " + max + ")");
    }
}

