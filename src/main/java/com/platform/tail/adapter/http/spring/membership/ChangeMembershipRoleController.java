package com.platform.tail.adapter.http.spring.membership;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.membership.application.command.ChangeMembershipRoleCommand;
import com.platform.tail.core.membership.application.result.ChangeMembershipRoleResult;
import com.platform.tail.core.membership.application.usecase.ChangeMembershipRoleUseCase;
import com.platform.tail.core.membership.domain.MembershipId;
import com.platform.tail.core.membership.domain.MembershipRole;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memberships")
public final class ChangeMembershipRoleController {
  private final ChangeMembershipRoleUseCase useCase;

  public ChangeMembershipRoleController(ChangeMembershipRoleUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PatchMapping("/{membershipId}/role")
  public ResponseEntity<ChangeMembershipRoleHttpResponse> changeRole(
      @PathVariable String membershipId,
      @RequestBody ChangeMembershipRoleHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ChangeMembershipRoleResult result = useCase.execute(new ChangeMembershipRoleCommand(
        MembershipId.of(UUID.fromString(membershipId)),
        MembershipRole.valueOf(request.role()),
        actor
    ));

    return ResponseEntity.ok(new ChangeMembershipRoleHttpResponse(
        result.membershipId().value().toString(),
        result.userId().value().toString(),
        result.organizationId().value().toString(),
        result.role().name()
    ));
  }
}
