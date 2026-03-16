package com.platform.tail.adapter.http.spring.organization;

import com.platform.tail.core.organization.application.command.CreateMerchantOrganizationCommand;
import com.platform.tail.core.organization.application.result.CreateMerchantOrganizationResult;
import com.platform.tail.core.organization.application.usecase.CreateMerchantOrganizationUseCase;
import com.platform.tail.core.organization.domain.OrganizationCode;
import com.platform.tail.core.organization.domain.OrganizationName;
import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/organizations")
public final class CreateMerchantOrganizationController {
  private final CreateMerchantOrganizationUseCase useCase;

  public CreateMerchantOrganizationController(CreateMerchantOrganizationUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @PostMapping("/merchants")
  public ResponseEntity<CreateMerchantOrganizationHttpResponse> createMerchant(
      @RequestBody CreateMerchantOrganizationHttpRequest request,
      HttpServletRequest httpRequest
  ) {
    Objects.requireNonNull(request, "request");

    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    CreateMerchantOrganizationCommand command = new CreateMerchantOrganizationCommand(
        OrganizationName.of(request.name()),
        OrganizationCode.of(request.code()),
        actor
    );

    CreateMerchantOrganizationResult result = useCase.execute(command);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(new CreateMerchantOrganizationHttpResponse(result.organizationId().value().toString()));
  }
}
