package com.platform.tail.adapter.http.spring.user;

import java.util.List;

public record ListAssignableOrganizationsHttpResponse(
    List<AssignableOrganizationDto> items,
    PageMetadata page,
    List<String> allowedTypes
) {
  public record AssignableOrganizationDto(
      String id,
      String name,
      String code,
      String type,
      String parentName
  ) {
  }

  public record PageMetadata(
      int page,
      int size,
      long totalItems,
      int totalPages,
      boolean hasNext,
      boolean hasPrevious
  ) {
  }
}
