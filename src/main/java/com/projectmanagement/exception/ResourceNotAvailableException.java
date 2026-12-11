package com.projectmanagement.exception;

import com.projectmanagement.enums.ResourceStatus;
import org.springframework.http.HttpStatus;

public class ResourceNotAvailableException extends ApiException {
    public ResourceNotAvailableException(String resourceName, ResourceStatus status) {
        super(HttpStatus.UNPROCESSABLE_ENTITY,
                "Resource '" + resourceName + "' cannot be assigned to a new task because its status is "
                        + status + " (only AVAILABLE resources can be assigned)");
    }
}

