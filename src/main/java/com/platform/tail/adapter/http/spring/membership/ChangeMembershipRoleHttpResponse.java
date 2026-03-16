package com.platform.tail.adapter.http.spring.membership;

public record ChangeMembershipRoleHttpResponse(
    String membershipId,
    String userId,
    String organizationId,
    String role
) {
}
