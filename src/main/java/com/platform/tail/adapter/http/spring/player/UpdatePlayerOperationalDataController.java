package com.platform.tail.adapter.http.spring.player;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.player.application.command.UpdatePlayerOperationalDataCommand;
import com.platform.tail.core.player.application.result.UpdatePlayerOperationalDataResult;
import com.platform.tail.core.player.application.usecase.UpdatePlayerOperationalDataUseCase;
import com.platform.tail.core.player.domain.PlayerId;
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
public final class UpdatePlayerOperationalDataController {
  private final UpdatePlayerOperationalDataUseCase useCase;

  public UpdatePlayerOperationalDataController(UpdatePlayerOperationalDataUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PatchMapping("/{playerId}")
  public ResponseEntity<UpdatePlayerResponse> updatePlayer(
      @PathVariable String playerId,
      @RequestBody UpdatePlayerRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    UpdatePlayerOperationalDataResult result = useCase.execute(new UpdatePlayerOperationalDataCommand(
        PlayerId.of(UUID.fromString(playerId)),
        request.displayName(),
        actor
    ));

    return ResponseEntity.ok(new UpdatePlayerResponse(
        result.playerId().value().toString(),
        result.username(),
        result.code(),
        result.displayName(),
        result.status().name()
    ));
  }

  public record UpdatePlayerRequest(String displayName) {}
  public record UpdatePlayerResponse(String playerId, String username, String code, String displayName, String status) {}
}
