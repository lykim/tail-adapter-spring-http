package com.platform.tail.adapter.http.spring.user;

import java.util.List;
import java.util.Set;

public record LoginHttpResponse(
    String accessToken,
    String tokenType,
    List<MembershipResponse> memberships
) {
  public record MembershipResponse(
      String organizationId,
      String organizationType,
      String role,
      Set<String> permissions
  ) {}
}
