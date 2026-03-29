package com.platform.tail.adapter.http.spring.membership;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.membership.application.query.ViewUserMembershipsQuery;
import com.platform.tail.core.membership.application.result.ViewUserMembershipsResult;
import com.platform.tail.core.membership.application.usecase.ViewUserMembershipsUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.UserId;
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
@RequestMapping("/api/v1/memberships")
public final class ViewUserMembershipsController {

  private final ViewUserMembershipsUseCase useCase;

  public ViewUserMembershipsController(ViewUserMembershipsUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping
  public ResponseEntity<ViewUserMembershipsHttpResponse> viewUserMemberships(
      @RequestParam("userId") String userId,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewUserMembershipsResult result = useCase.execute(new ViewUserMembershipsQuery(
        UserId.of(UUID.fromString(userId)),
        actor
    ));

    List<MembershipItemResponse> items = result.items().stream()
        .map(item -> new MembershipItemResponse(
            item.organizationId().value().toString(),
            item.organizationName(),
            item.organizationCode(),
            item.organizationType() != null ? item.organizationType().name() : null,
            item.role().name(),
            item.status().name()
        ))
        .toList();

    return ResponseEntity.ok(new ViewUserMembershipsHttpResponse(items));
  }

  public record ViewUserMembershipsHttpResponse(List<MembershipItemResponse> items) {}

  public record MembershipItemResponse(
      String organizationId,
      String organizationName,
      String organizationCode,
      String organizationType,
      String role,
      String status
  ) {}
}
