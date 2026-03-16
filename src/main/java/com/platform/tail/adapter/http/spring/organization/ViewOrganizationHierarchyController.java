package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.query.ViewOrganizationHierarchyQuery;
import com.platform.tail.core.organization.application.result.ViewOrganizationHierarchyResult;
import com.platform.tail.core.organization.application.result.ViewOrganizationHierarchyResult.OrganizationNode;
import com.platform.tail.core.organization.application.usecase.ViewOrganizationHierarchyUseCase;
import com.platform.tail.core.organization.domain.Organization;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public final class ViewOrganizationHierarchyController {
  private final ViewOrganizationHierarchyUseCase useCase;

  public ViewOrganizationHierarchyController(ViewOrganizationHierarchyUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping("/hierarchy")
  public ResponseEntity<ViewOrganizationHierarchyHttpResponse> getHierarchy(
      @RequestParam(required = false) String rootId,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    OrganizationId rootOrgId = rootId != null ? OrganizationId.of(UUID.fromString(rootId)) : null;

    ViewOrganizationHierarchyResult result = useCase.execute(
        new ViewOrganizationHierarchyQuery(rootOrgId, actor)
    );

    List<ViewOrganizationHierarchyHttpResponse.OrganizationNodeDto> dtos = result.nodes().stream()
        .map(this::toDto)
        .toList();

    return ResponseEntity.ok(new ViewOrganizationHierarchyHttpResponse(dtos));
  }

  private ViewOrganizationHierarchyHttpResponse.OrganizationNodeDto toDto(OrganizationNode node) {
    Organization org = node.organization();
    List<ViewOrganizationHierarchyHttpResponse.OrganizationNodeDto> childDtos = node.children().stream()
        .map(this::toDto)
        .toList();

    return new ViewOrganizationHierarchyHttpResponse.OrganizationNodeDto(
        org.id().value().toString(),
        org.type().name(),
        org.parentId() != null ? org.parentId().value().toString() : null,
        org.name().value(),
        org.code().value(),
        org.status().name(),
        childDtos
    );
  }
}
