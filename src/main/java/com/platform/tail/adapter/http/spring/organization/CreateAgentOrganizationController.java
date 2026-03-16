package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.command.CreateAgentOrganizationCommand;
import com.platform.tail.core.organization.application.result.CreateAgentOrganizationResult;
import com.platform.tail.core.organization.application.usecase.CreateAgentOrganizationUseCase;
import com.platform.tail.core.organization.domain.OrganizationCode;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.organization.domain.OrganizationName;
import com.platform.tail.core.user.domain.AuthenticatedUser;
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
@RequestMapping("/api/v1/organizations")
public final class CreateAgentOrganizationController {
  private final CreateAgentOrganizationUseCase useCase;

  public CreateAgentOrganizationController(CreateAgentOrganizationUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping("/agents")
  public ResponseEntity<CreateAgentOrganizationHttpResponse> createAgent(
      @RequestBody CreateAgentOrganizationHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    Objects.requireNonNull(request, "request");

    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    CreateAgentOrganizationCommand command = new CreateAgentOrganizationCommand(
        OrganizationName.of(request.name()),
        OrganizationCode.of(request.code()),
        OrganizationId.of(UUID.fromString(request.parentOrganizationId())),
        actor
    );

    CreateAgentOrganizationResult result = useCase.execute(command);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(new CreateAgentOrganizationHttpResponse(result.organizationId().value().toString()));
  }
}
