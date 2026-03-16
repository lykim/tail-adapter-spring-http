package com.platform.tail.adapter.http.spring.player;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.organization.domain.OrganizationId;
import com.platform.tail.core.player.application.command.CreatePlayerCommand;
import com.platform.tail.core.player.application.result.CreatePlayerResult;
import com.platform.tail.core.player.application.usecase.CreatePlayerUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/players")
public final class CreatePlayerController {
  private final CreatePlayerUseCase useCase;

  public CreatePlayerController(CreatePlayerUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping
  public ResponseEntity<CreatePlayerHttpResponse> createPlayer(
      @RequestBody CreatePlayerHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    OrganizationId parentAgentOrgId = request.parentAgentOrganizationId() != null
        ? OrganizationId.of(UUID.fromString(request.parentAgentOrganizationId()))
        : null;

    CreatePlayerResult result = useCase.execute(new CreatePlayerCommand(
        request.username(),
        request.code(),
        request.displayName(),
        OrganizationId.of(UUID.fromString(request.registeredOrganizationId())),
        parentAgentOrgId,
        actor
    ));

    return ResponseEntity.status(HttpStatus.CREATED).body(new CreatePlayerHttpResponse(
        result.playerId().value().toString(),
        result.username(),
        result.code(),
        result.displayName(),
        result.registeredOrganizationId().value().toString(),
        result.parentAgentOrganizationId() != null ? result.parentAgentOrganizationId().value().toString() : null,
        result.status().name()
    ));
  }
}
