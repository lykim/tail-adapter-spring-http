package com.platform.tail.adapter.http.spring.player;

public record CreatePlayerHttpResponse(
    String playerId,
    String username,
    String code,
    String displayName,
    String registeredOrganizationId,
    String parentAgentOrganizationId,
    String status
) {
}
