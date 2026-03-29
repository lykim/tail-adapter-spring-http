package com.platform.tail.adapter.http.spring.user;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.domain.OrganizationType;
import com.platform.tail.core.shared.query.PageRequest;
import com.platform.tail.core.shared.query.SortDirection;
import com.platform.tail.core.user.application.query.ListAssignableOrganizationsQuery;
import com.platform.tail.core.user.application.query.ListAssignableOrganizationsQuery.AssignableOrgSortField;
import com.platform.tail.core.user.application.result.ListAssignableOrganizationsResult;
import com.platform.tail.core.user.application.result.ListAssignableOrganizationsResult.AssignableOrganization;
import com.platform.tail.core.user.application.usecase.ListAssignableOrganizationsUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
public final class ListAssignableOrganizationsController {
  private final ListAssignableOrganizationsUseCase useCase;

  public ListAssignableOrganizationsController(ListAssignableOrganizationsUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping("/assignable-organizations")
  public ResponseEntity<ListAssignableOrganizationsHttpResponse> listAssignableOrganizations(
      HttpServletRequest httpRequest,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String sortBy,
      @RequestParam(required = false) String sortDir
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    OrganizationType orgType = null;
    if (type != null && !type.isBlank()) {
      try {
        orgType = OrganizationType.valueOf(type.toUpperCase());
      } catch (IllegalArgumentException ignored) {
      }
    }

    ListAssignableOrganizationsQuery query = new ListAssignableOrganizationsQuery(
        actor,
        PageRequest.of(page, size),
        search,
        orgType,
        AssignableOrgSortField.fromString(sortBy),
        SortDirection.fromString(sortDir)
    );

    ListAssignableOrganizationsResult result = useCase.execute(query);

    List<ListAssignableOrganizationsHttpResponse.AssignableOrganizationDto> dtos = result.page().items().stream()
        .map(this::toDto)
        .toList();

    ListAssignableOrganizationsHttpResponse.PageMetadata pageMeta = new ListAssignableOrganizationsHttpResponse.PageMetadata(
        result.page().page(),
        result.page().size(),
        result.page().totalItems(),
        result.page().totalPages(),
        result.page().hasNext(),
        result.page().hasPrevious()
    );

    List<String> allowedTypes = result.allowedTypes().stream()
        .map(OrganizationType::name)
        .toList();

    return ResponseEntity.ok(new ListAssignableOrganizationsHttpResponse(dtos, pageMeta, allowedTypes));
  }

  private ListAssignableOrganizationsHttpResponse.AssignableOrganizationDto toDto(AssignableOrganization org) {
    return new ListAssignableOrganizationsHttpResponse.AssignableOrganizationDto(
        org.id(),
        org.name(),
        org.code(),
        org.type().name(),
        org.parentName()
    );
  }
}
