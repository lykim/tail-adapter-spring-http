package com.platform.tail.adapter.http.spring.user;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.adapter.http.spring.user.CreateBackofficeUserHttpRequest.MembershipAssignmentRequest;
import com.platform.tail.adapter.http.spring.user.CreateBackofficeUserHttpResponse.CreatedMembershipResponse;
import com.platform.tail.core.membership.domain.MembershipRole;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.user.application.command.CreateBackofficeUserCommand;
import com.platform.tail.core.user.application.command.CreateBackofficeUserCommand.MembershipAssignment;
import com.platform.tail.core.user.application.result.CreateBackofficeUserResult;
import com.platform.tail.core.user.application.usecase.CreateBackofficeUserUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.UserStatus;
import com.platform.tail.core.user.domain.Username;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public final class CreateBackofficeUserController {
  private final CreateBackofficeUserUseCase useCase;

  public CreateBackofficeUserController(CreateBackofficeUserUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping
  public ResponseEntity<CreateBackofficeUserHttpResponse> createUser(
      @RequestBody CreateBackofficeUserHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    List<MembershipAssignment> memberships = request.memberships().stream()
        .map(this::toMembershipAssignment)
        .toList();

    CreateBackofficeUserResult result = useCase.execute(new CreateBackofficeUserCommand(
        Username.of(request.username()),
        request.password(),
        UserStatus.valueOf(request.status()),
        memberships,
        actor
    ));

    List<CreatedMembershipResponse> membershipResponses = result.memberships().stream()
        .map(m -> new CreatedMembershipResponse(
            m.membershipId().value().toString(),
            m.organizationId().value().toString(),
            m.role().name()
        ))
        .toList();

    return ResponseEntity.status(HttpStatus.CREATED).body(new CreateBackofficeUserHttpResponse(
        result.userId().value().toString(),
        result.username().value(),
        result.status().name(),
        membershipResponses
    ));
  }

  private MembershipAssignment toMembershipAssignment(MembershipAssignmentRequest req) {
    return new MembershipAssignment(
        OrganizationId.of(UUID.fromString(req.organizationId())),
        MembershipRole.valueOf(req.role())
    );
  }
}
