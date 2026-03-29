package com.platform.tail.adapter.http.spring.audit;

import java.util.List;

public record ViewAuditTrailHttpResponse(
    List<AuditEventDto> items,
    PageMetadata page
) {

  public record AuditEventDto(
      String timestamp,
      String action,
      String targetType,
      String targetId,
      ActorDto actor,
      Object before,
      Object after
  ) {}

  public record ActorDto(
      String userId,
      String username,
      String organizationType,
      String organizationId,
      String role
  ) {}

  public record PageMetadata(
      int page,
      int size,
      long totalItems,
      int totalPages,
      boolean hasNext,
      boolean hasPrevious
  ) {}
}
