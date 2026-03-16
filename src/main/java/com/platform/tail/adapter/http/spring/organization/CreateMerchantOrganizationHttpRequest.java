package com.platform.tail.adapter.http.spring.organization;

public record CreateMerchantOrganizationHttpRequest(
    String name,
    String code
) {
}
