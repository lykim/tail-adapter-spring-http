package com.platform.tail.adapter.http.spring.organization;

import java.util.List;

public record ViewOrganizationsHttpResponse(List<OrganizationDto> organizations) {

  public record OrganizationDto(
      String id,
      String type,
      String parentId,
      String name,
      String code,
      String status
  ) {
  }
}
