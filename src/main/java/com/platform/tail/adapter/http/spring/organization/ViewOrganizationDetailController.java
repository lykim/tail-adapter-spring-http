package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.query.ViewOrganizationDetailQuery;
import com.platform.tail.core.organization.application.result.ViewOrganizationDetailResult;
import com.platform.tail.core.organization.application.usecase.ViewOrganizationDetailUseCase;
import com.platform.tail.core.organization.domain.Organization;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public final class ViewOrganizationDetailController {
  private final ViewOrganizationDetailUseCase useCase;

  public ViewOrganizationDetailController(ViewOrganizationDetailUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrganizationHttpResponse> getById(
      @PathVariable("id") String id,
      HttpServletRequest httpRequest
  ) {
    Objects.requireNonNull(id, "id");

    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewOrganizationDetailResult result = useCase.execute(new ViewOrganizationDetailQuery(
        OrganizationId.of(UUID.fromString(id)),
        actor
    ));

    Organization organization = result.organization();

    return ResponseEntity.ok(new OrganizationHttpResponse(
        organization.id().value().toString(),
        organization.type().name(),
        organization.parentId() == null ? null : organization.parentId().value().toString(),
        organization.name().value(),
        organization.code().value(),
        organization.status().name()
    ));
  }
}
