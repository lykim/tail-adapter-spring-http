package com.platform.tail.adapter.http.spring.player;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.player.application.query.ViewPlayersByOrganizationQuery;
import com.platform.tail.core.player.application.result.ViewPlayersByOrganizationResult;
import com.platform.tail.core.player.application.usecase.ViewPlayersByOrganizationUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/players")
public final class ViewPlayersByOrganizationController {
  private final ViewPlayersByOrganizationUseCase useCase;

  public ViewPlayersByOrganizationController(ViewPlayersByOrganizationUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping
  public ResponseEntity<List<PlayerResponse>> getPlayers(
      @PathVariable String organizationId,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ViewPlayersByOrganizationResult result = useCase.execute(new ViewPlayersByOrganizationQuery(
        OrganizationId.of(UUID.fromString(organizationId)),
        actor
    ));

    List<PlayerResponse> response = result.players().stream()
        .map(p -> new PlayerResponse(
            p.playerId().value().toString(),
            p.username(),
            p.code(),
            p.displayName(),
            p.registeredOrganizationId().value().toString(),
            p.status().name()
        ))
        .toList();

    return ResponseEntity.ok(response);
  }

  public record PlayerResponse(
      String playerId,
      String username,
      String code,
      String displayName,
      String registeredOrganizationId,
      String status
  ) {}
}
