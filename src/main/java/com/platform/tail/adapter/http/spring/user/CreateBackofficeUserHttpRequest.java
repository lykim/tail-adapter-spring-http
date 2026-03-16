package com.platform.tail.adapter.http.spring.user;

public record CreateBackofficeUserHttpRequest(
    String username,
    String password,
    String status
) {
}
