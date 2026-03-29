package com.platform.tail.adapter.http.spring.user;

import com.platform.tail.adapter.http.spring.shared.RequestAttributes;
import com.platform.tail.core.user.application.query.SearchUsersQuery;
import com.platform.tail.core.user.application.result.SearchUsersResult;
import com.platform.tail.core.user.application.usecase.SearchUsersUseCase;
import com.platform.tail.core.user.domain.AuthenticatedUser;
import com.platform.tail.core.user.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
public final class SearchUsersController {

  private final SearchUsersUseCase useCase;

  public SearchUsersController(SearchUsersUseCase useCase) {
    this.useCase = Objects.requireNonNull(useCase, "useCase");
  }

  @GetMapping("/search")
  public ResponseEntity<SearchUsersHttpResponse> search(
      @RequestParam("q") String query,
      @RequestParam(value = "limit", defaultValue = "20") int limit,
      HttpServletRequest httpRequest
  ) {
    AuthenticatedUser actor = (AuthenticatedUser) httpRequest.getAttribute(RequestAttributes.AUTHENTICATED_USER);

    SearchUsersResult result = useCase.execute(new SearchUsersQuery(query, Math.min(limit, 50), actor));

    List<UserSearchItem> items = result.users().stream()
        .map(this::toSearchItem)
        .toList();

    return ResponseEntity.ok(new SearchUsersHttpResponse(items));
  }

  private UserSearchItem toSearchItem(User user) {
    return new UserSearchItem(
        user.id().value().toString(),
        user.username().value()
    );
  }

  public record SearchUsersHttpResponse(List<UserSearchItem> items) {}

  public record UserSearchItem(String id, String username) {}
}
