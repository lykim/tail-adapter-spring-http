package com.platform.tail.adapter.http.spring.organization;

public record ChangeOrganizationStatusHttpResponse(
    String organizationId,
    String status
) {
}
