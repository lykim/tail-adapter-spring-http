package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.query.ViewOrganizationsQuery;
import com.platform.tail.core.organization.application.result.ViewOrganizationsResult;
import com.platform.tail.core.organization.application.usecase.ViewOrganizationsUseCase;
import com.platform.tail.core.organization.domain.Organization;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/organizations")
public final class ViewOrganizationsController {
  private final ViewOrganizationsUseCase useCase;

  public ViewOrganizationsController(ViewOrganizationsUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping
  public ResponseEntity<ViewOrganizationsHttpResponse> listOrganizations(HttpServletRequest httpRequest) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewOrganizationsResult result = useCase.execute(new ViewOrganizationsQuery(actor));

    List<ViewOrganizationsHttpResponse.OrganizationDto> dtos = result.organizations().stream()
        .map(this::toDto)
        .toList();

    return ResponseEntity.ok(new ViewOrganizationsHttpResponse(dtos));
  }

  private ViewOrganizationsHttpResponse.OrganizationDto toDto(Organization org) {
    return new ViewOrganizationsHttpResponse.OrganizationDto(
        org.id().value().toString(),
        org.type().name(),
        org.parentId() != null ? org.parentId().value().toString() : null,
        org.name().value(),
        org.code().value(),
        org.status().name()
    );
  }
}
