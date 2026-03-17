package com.projectj.projectj_java.app.auth.application.usecase;

import com.projectj.projectj_java.app.auth.api.dto.request.LoginRequest;
import com.projectj.projectj_java.app.auth.api.dto.response.LoginResponse;

public interface LoginUseCase {
    LoginResponse login(LoginRequest request);
}
