package com.platform.tail.adapter.http.spring.organization;

import java.util.List;

public record ViewOrganizationsHttpResponse(
    List<OrganizationDto> items,
    PageMetadata page,
    List<String> allowedTypes
) {

  public record OrganizationDto(
      String id,
      String type,
      String parentId,
      String name,
      String code,
      String status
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
