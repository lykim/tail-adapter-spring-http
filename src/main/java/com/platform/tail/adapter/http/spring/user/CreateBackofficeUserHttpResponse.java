package com.platform.tail.adapter.http.spring.user;

import java.util.List;

public record CreateBackofficeUserHttpResponse(
    String userId,
    String username,
    String status,
    List<CreatedMembershipResponse> memberships
) {
  public record CreatedMembershipResponse(
      String membershipId,
      String organizationId,
      String role
  ) {
  }
}
