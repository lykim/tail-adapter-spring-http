package com.platform.tail.adapter.http.spring.membership;

public record AssignMembershipHttpRequest(
    String userId,
    String organizationId,
    String role,
    String status
) {
}
