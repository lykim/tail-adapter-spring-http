package com.platform.tail.adapter.http.spring.organization;

public record CreateAgentOrganizationHttpRequest(
    String name,
    String code,
    String parentOrganizationId
) {
}
