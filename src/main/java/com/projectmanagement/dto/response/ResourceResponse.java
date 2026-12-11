package com.projectmanagement.dto.response;

import com.projectmanagement.enums.ResourceStatus;

public record ResourceResponse(Long id, String name, String email, String designation, ResourceStatus status) {
}
