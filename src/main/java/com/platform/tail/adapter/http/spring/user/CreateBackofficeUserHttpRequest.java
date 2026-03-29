package com.platform.tail.adapter.http.spring.user;

import java.util.List;

public record CreateBackofficeUserHttpRequest(
    String username,
    String password,
    String status,
    List<MembershipAssignmentRequest> memberships
) {
  public record MembershipAssignmentRequest(
      String organizationId,
      String role
  ) {
  }
}
