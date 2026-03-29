package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.application.query.OrganizationFilter;
import com.platform.tail.core.organization.application.query.OrganizationSortField;
import com.platform.tail.core.organization.application.query.ViewOrganizationsQuery;
import com.platform.tail.core.organization.application.result.ViewOrganizationsResult;
import com.platform.tail.core.organization.application.usecase.ViewOrganizationsUseCase;
import com.platform.tail.core.organization.domain.Organization;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.organization.domain.OrganizationStatus;
import com.platform.tail.core.organization.domain.OrganizationType;
import com.platform.tail.core.shared.query.PageRequest;
import com.platform.tail.core.shared.query.PageResult;
import com.platform.tail.core.shared.query.SortDirection;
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
public final class ViewOrganizationsController {
  private final ViewOrganizationsUseCase useCase;

  public ViewOrganizationsController(ViewOrganizationsUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping
  public ResponseEntity<ViewOrganizationsHttpResponse> listOrganizations(
      HttpServletRequest httpRequest,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String parentId,
      @RequestParam(required = false) String sortBy,
      @RequestParam(required = false) String sortDir
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewOrganizationsQuery query = new ViewOrganizationsQuery(
        actor,
        PageRequest.of(page, size),
        buildFilter(search, type, status, parentId),
        OrganizationSortField.fromString(sortBy),
        SortDirection.fromString(sortDir)
    );

    ViewOrganizationsResult result = useCase.execute(query);
    PageResult<Organization> pageResult = result.page();

    List<ViewOrganizationsHttpResponse.OrganizationDto> dtos = pageResult.items().stream()
        .map(this::toDto)
        .toList();

    ViewOrganizationsHttpResponse.PageMetadata pageMeta = new ViewOrganizationsHttpResponse.PageMetadata(
        pageResult.page(),
        pageResult.size(),
        pageResult.totalItems(),
        pageResult.totalPages(),
        pageResult.hasNext(),
        pageResult.hasPrevious()
    );

    List<String> allowedTypes = result.allowedTypes().stream()
        .map(OrganizationType::name)
        .toList();

    return ResponseEntity.ok(new ViewOrganizationsHttpResponse(dtos, pageMeta, allowedTypes));
  }

  private OrganizationFilter buildFilter(String search, String type, String status, String parentId) {
    OrganizationType orgType = null;
    if (type != null && !type.isBlank()) {
      try {
        orgType = OrganizationType.valueOf(type.toUpperCase());
      } catch (IllegalArgumentException ignored) {
      }
    }

    OrganizationStatus orgStatus = null;
    if (status != null && !status.isBlank()) {
      try {
        orgStatus = OrganizationStatus.valueOf(status.toUpperCase());
      } catch (IllegalArgumentException ignored) {
      }
    }

    OrganizationId orgParentId = null;
    if (parentId != null && !parentId.isBlank()) {
      try {
        orgParentId = OrganizationId.of(UUID.fromString(parentId));
      } catch (IllegalArgumentException ignored) {
      }
    }

    return new OrganizationFilter(search, orgType, orgStatus, orgParentId);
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
