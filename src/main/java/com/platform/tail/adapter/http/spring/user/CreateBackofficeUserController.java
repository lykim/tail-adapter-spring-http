package com.platform.tail.adapter.http.spring.user;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.user.application.command.CreateBackofficeUserCommand;
import com.platform.tail.core.user.application.result.CreateBackofficeUserResult;
import com.platform.tail.core.user.application.usecase.CreateBackofficeUserUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.UserStatus;
import com.platform.tail.core.user.domain.Username;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
public final class CreateBackofficeUserController {
  private final CreateBackofficeUserUseCase useCase;

  public CreateBackofficeUserController(CreateBackofficeUserUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping
  public ResponseEntity<CreateBackofficeUserHttpResponse> createUser(
      @RequestBody CreateBackofficeUserHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    CreateBackofficeUserResult result = useCase.execute(new CreateBackofficeUserCommand(
        Username.of(request.username()),
        request.password(),
        UserStatus.valueOf(request.status()),
        actor
    ));

    return ResponseEntity.status(HttpStatus.CREATED).body(new CreateBackofficeUserHttpResponse(
        result.userId().value().toString(),
        result.username().value(),
        result.status().name()
    ));
  }
}
