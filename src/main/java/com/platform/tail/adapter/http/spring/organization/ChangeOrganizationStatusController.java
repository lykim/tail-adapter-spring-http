package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.command.ChangeOrganizationStatusCommand;
import com.platform.tail.core.organization.application.result.ChangeOrganizationStatusResult;
import com.platform.tail.core.organization.application.usecase.ChangeOrganizationStatusUseCase;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.organization.domain.OrganizationStatus;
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
@RequestMapping("/api/v1/organizations")
public final class ChangeOrganizationStatusController {
  private final ChangeOrganizationStatusUseCase useCase;

  public ChangeOrganizationStatusController(ChangeOrganizationStatusUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PatchMapping("/{organizationId}/status")
  public ResponseEntity<ChangeOrganizationStatusHttpResponse> changeStatus(
      @PathVariable String organizationId,
      @RequestBody ChangeOrganizationStatusHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    Objects.requireNonNull(request, "request");

    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ChangeOrganizationStatusCommand command = new ChangeOrganizationStatusCommand(
        OrganizationId.of(UUID.fromString(organizationId)),
        OrganizationStatus.valueOf(request.status().toUpperCase()),
        actor
    );

    ChangeOrganizationStatusResult result = useCase.execute(command);

    return ResponseEntity.ok(new ChangeOrganizationStatusHttpResponse(
        result.organizationId().value().toString(),
        result.status().name()
    ));
  }
}
