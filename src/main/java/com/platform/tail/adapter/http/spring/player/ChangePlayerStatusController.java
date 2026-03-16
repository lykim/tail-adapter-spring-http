package com.platform.tail.adapter.http.spring.player;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.player.application.command.ChangePlayerStatusCommand;
import com.platform.tail.core.player.application.result.ChangePlayerStatusResult;
import com.platform.tail.core.player.application.usecase.ChangePlayerStatusUseCase;
import com.platform.tail.core.player.domain.PlayerId;
import com.platform.tail.core.player.domain.PlayerStatus;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/players")
public final class ChangePlayerStatusController {
  private final ChangePlayerStatusUseCase useCase;

  public ChangePlayerStatusController(ChangePlayerStatusUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PatchMapping("/{playerId}/status")
  public ResponseEntity<ChangePlayerStatusResponse> changeStatus(
      @PathVariable String playerId,
      @RequestBody ChangePlayerStatusRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    ChangePlayerStatusResult result = useCase.execute(new ChangePlayerStatusCommand(
        PlayerId.of(UUID.fromString(playerId)),
        PlayerStatus.valueOf(request.status()),
        actor
    ));

    return ResponseEntity.ok(new ChangePlayerStatusResponse(
        result.playerId().value().toString(),
        result.displayName(),
        result.status().name()
    ));
  }

  public record ChangePlayerStatusRequest(String status) {}
  public record ChangePlayerStatusResponse(String playerId, String displayName, String status) {}
}
