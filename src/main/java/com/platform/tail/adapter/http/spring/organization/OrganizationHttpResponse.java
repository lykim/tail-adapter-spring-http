package com.platform.tail.adapter.http.spring.organization;

public record OrganizationHttpResponse(
    String id,
    String type,
    String parentId,
    String name,
    String code,
    String status
) {
}
