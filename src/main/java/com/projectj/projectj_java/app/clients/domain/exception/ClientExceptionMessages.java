package com.projectj.projectj_java.app.clients.domain.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClientExceptionMessages {
    CLIENT_NOT_FOUND("Client not found"),
    EMAIL_ALREADY_EXISTS("Client email already exists"),
    DOCUMENT_ALREADY_EXISTS("Client document already exists"),
    CLIENT_ROLE_NOT_FOUND("CLIENT role not found in system"),
    USER_CREATION_FAILED("Failed to create user for client"),
    UNEXPECTED_ERROR("An unexpected error occurred");

    private final String message;
}
