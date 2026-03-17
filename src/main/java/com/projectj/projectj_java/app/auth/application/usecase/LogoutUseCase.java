package com.projectj.projectj_java.app.auth.application.usecase;

import com.projectj.projectj_java.app.auth.api.dto.response.LogoutResponse;

public interface LogoutUseCase {
    LogoutResponse logout(String token);
}
