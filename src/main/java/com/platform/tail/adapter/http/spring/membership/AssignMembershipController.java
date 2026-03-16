package com.platform.tail.adapter.http.spring.membership;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.membership.application.command.AssignMembershipCommand;
import com.platform.tail.core.membership.application.result.AssignMembershipResult;
import com.platform.tail.core.membership.application.usecase.AssignMembershipUseCase;
import com.platform.tail.core.membership.domain.MembershipRole;
import com.platform.tail.core.membership.domain.MembershipStatus;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.UserId;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memberships")
public final class AssignMembershipController {
  private final AssignMembershipUseCase useCase;

  public AssignMembershipController(AssignMembershipUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping
  public ResponseEntity<AssignMembershipHttpResponse> assignMembership(
      @RequestBody AssignMembershipHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    AssignMembershipResult result = useCase.execute(new AssignMembershipCommand(
        UserId.of(UUID.fromString(request.userId())),
        OrganizationId.of(UUID.fromString(request.organizationId())),
        MembershipRole.valueOf(request.role()),
        MembershipStatus.valueOf(request.status()),
        actor
    ));

    return ResponseEntity.status(HttpStatus.CREATED).body(new AssignMembershipHttpResponse(
        result.membershipId().value().toString(),
        result.userId().value().toString(),
        result.organizationId().value().toString(),
        result.role().name(),
        result.status().name()
    ));
  }
}
