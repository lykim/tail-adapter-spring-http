package com.platform.tail.adapter.http.spring.player;

public record CreatePlayerHttpRequest(
    String username,
    String code,
    String displayName,
    String registeredOrganizationId,
    String parentAgentOrganizationId
) {
}
