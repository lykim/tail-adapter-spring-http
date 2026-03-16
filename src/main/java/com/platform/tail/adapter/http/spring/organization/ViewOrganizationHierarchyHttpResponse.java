package com.platform.tail.adapter.http.spring.organization;

import java.util.List;

public record ViewOrganizationHierarchyHttpResponse(List<OrganizationNodeDto> nodes) {

  public record OrganizationNodeDto(
      String id,
      String type,
      String parentId,
      String name,
      String code,
      String status,
      List<OrganizationNodeDto> children
  ) {
  }
}
