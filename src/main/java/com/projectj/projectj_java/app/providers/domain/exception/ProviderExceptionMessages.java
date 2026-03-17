package com.projectj.projectj_java.app.providers.domain.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProviderExceptionMessages {
    PROVIDER_NOT_FOUND("Provider not found"),
    PROVIDER_EMAIL_ALREADY_EXISTS("Provider with this email already exists"),
    UNEXPECTED_ERROR("An unexpected error occurred");

    private final String message;
}
