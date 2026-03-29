package com.platform.tail.adapter.http.spring.audit;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.audit.application.query.AuditTrailFilter;
import com.platform.tail.core.audit.application.query.AuditTrailSortField;
import com.platform.tail.core.audit.application.query.ViewAuditTrailQuery;
import com.platform.tail.core.audit.application.result.ViewAuditTrailResult;
import com.platform.tail.core.audit.application.usecase.ViewAuditTrailUseCase;
import com.platform.tail.core.audit.domain.ActorInfo;
import com.platform.tail.core.audit.domain.AuditEvent;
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

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/audit-trail")
public final class ViewAuditTrailController {

  private final ViewAuditTrailUseCase useCase;

  public ViewAuditTrailController(ViewAuditTrailUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping
  public ResponseEntity<ViewAuditTrailHttpResponse> getAuditTrail(
      HttpServletRequest httpRequest,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size,
      @RequestParam(required = false) String action,
      @RequestParam(required = false) String targetType,
      @RequestParam(required = false) String targetId,
      @RequestParam(required = false) String actorUsername,
      @RequestParam(required = false) String fromDate,
      @RequestParam(required = false) String toDate,
      @RequestParam(required = false) String sortBy,
      @RequestParam(required = false) String sortDir
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewAuditTrailQuery query = new ViewAuditTrailQuery(
        actor,
        PageRequest.of(page, size),
        buildFilter(action, targetType, targetId, actorUsername, fromDate, toDate),
        AuditTrailSortField.fromString(sortBy),
        parseSortDirection(sortDir)
    );

    ViewAuditTrailResult result = useCase.execute(query);
    PageResult<AuditEvent> pageResult = result.page();

    List<ViewAuditTrailHttpResponse.AuditEventDto> dtos = pageResult.items().stream()
        .map(this::toDto)
        .toList();

    var pageMeta = new ViewAuditTrailHttpResponse.PageMetadata(
        pageResult.page(),
        pageResult.size(),
        pageResult.totalItems(),
        pageResult.totalPages(),
        pageResult.hasNext(),
        pageResult.hasPrevious()
    );

    return ResponseEntity.ok(new ViewAuditTrailHttpResponse(dtos, pageMeta));
  }

  private AuditTrailFilter buildFilter(
      String action, String targetType, String targetId,
      String actorUsername, String fromDate, String toDate
  ) {
    Instant from = parseInstant(fromDate);
    Instant to = parseInstant(toDate);
    return new AuditTrailFilter(action, targetType, targetId, actorUsername, from, to);
  }

  private SortDirection parseSortDirection(String sortDir) {
    if (sortDir == null || sortDir.isBlank()) {
      return SortDirection.DESC;
    }
    return SortDirection.fromString(sortDir);
  }

  private Instant parseInstant(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      return Instant.parse(value);
    } catch (Exception e) {
      return null;
    }
  }

  private ViewAuditTrailHttpResponse.AuditEventDto toDto(AuditEvent event) {
    ActorInfo a = event.actor();
    var actorDto = new ViewAuditTrailHttpResponse.ActorDto(
        a.userId(), a.username(), a.organizationType(), a.organizationId(), a.role()
    );
    return new ViewAuditTrailHttpResponse.AuditEventDto(
        event.timestamp().toString(),
        event.action(),
        event.targetType(),
        event.targetId(),
        actorDto,
        event.before(),
        event.after()
    );
  }
}
