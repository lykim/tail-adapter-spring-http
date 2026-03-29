package com.platform.tail.adapter.http.spring.membership;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.membership.application.command.ReplaceUserMembershipsCommand;
import com.platform.tail.core.membership.application.result.ReplaceUserMembershipsResult;
import com.platform.tail.core.membership.application.usecase.ReplaceUserMembershipsUseCase;
import com.platform.tail.core.membership.domain.MembershipRole;
import com.platform.tail.core.membership.domain.MembershipStatus;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.UserId;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memberships")
public final class ReplaceUserMembershipsController {

  private final ReplaceUserMembershipsUseCase useCase;

  public ReplaceUserMembershipsController(ReplaceUserMembershipsUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PutMapping("/user/{userId}")
  public ResponseEntity<ReplaceUserMembershipsHttpResponse> replaceMemberships(
      @PathVariable("userId") String userId,
      @RequestBody ReplaceUserMembershipsHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    List<ReplaceUserMembershipsCommand.MembershipEntry> entries = request.memberships().stream()
        .map(e -> new ReplaceUserMembershipsCommand.MembershipEntry(
            OrganizationId.of(UUID.fromString(e.organizationId())),
            MembershipRole.valueOf(e.role()),
            MembershipStatus.valueOf(e.status())
        ))
        .toList();

    ReplaceUserMembershipsResult result = useCase.execute(new ReplaceUserMembershipsCommand(
        UserId.of(UUID.fromString(userId)),
        entries,
        actor
    ));

    return ResponseEntity.ok(new ReplaceUserMembershipsHttpResponse(
        result.totalAssigned(),
        result.assignedOrganizationIds()
    ));
  }

  public record ReplaceUserMembershipsHttpRequest(List<MembershipEntryRequest> memberships) {}

  public record MembershipEntryRequest(String organizationId, String role, String status) {}

  public record ReplaceUserMembershipsHttpResponse(int totalAssigned, List<String> assignedOrganizationIds) {}
}
