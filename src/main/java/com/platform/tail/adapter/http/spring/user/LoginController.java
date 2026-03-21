package com.platform.tail.adapter.http.spring.user;

import com.platform.tail.core.user.application.command.LoginCommand;
import com.platform.tail.core.user.application.result.LoginResult;
import com.platform.tail.core.user.application.usecase.LoginUseCase;
import com.platform.tail.core.user.domain.Username;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
public final class LoginController {
  private final LoginUseCase loginUseCase;

  public LoginController(LoginUseCase loginUseCase) {
    this.loginUseCase = Objects.requireNonNull(loginUseCase, "loginUseCase");
  }

  @PostMapping("/login")
  public ResponseEntity<LoginHttpResponse> login(@RequestBody LoginHttpRequest request) {
    Objects.requireNonNull(request, "request");

    LoginResult result = loginUseCase.execute(new LoginCommand(
        Username.of(request.username()),
        request.password()
    ));

    var memberships = result.memberships().stream()
        .map(m -> new LoginHttpResponse.MembershipResponse(
            m.organizationId().value().toString(),
            m.organizationType().name(),
            m.role().name(),
            m.permissions().stream().map(p -> p.value()).collect(Collectors.toSet())
        ))
        .toList();

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(new LoginHttpResponse(result.accessToken(), "Bearer", memberships));
  }
}
