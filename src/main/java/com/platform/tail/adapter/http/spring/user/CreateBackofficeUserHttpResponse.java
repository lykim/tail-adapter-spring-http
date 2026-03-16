package com.platform.tail.adapter.http.spring.user;

public record CreateBackofficeUserHttpResponse(
    String userId,
    String username,
    String status
) {
}
