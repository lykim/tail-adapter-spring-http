package com.platform.tail.adapter.http.spring.membership;

public record AssignMembershipHttpResponse(
    String membershipId,
    String userId,
    String organizationId,
    String role,
    String status
) {
}
