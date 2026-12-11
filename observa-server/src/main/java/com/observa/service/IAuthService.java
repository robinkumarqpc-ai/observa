package com.observa.service;

import com.observa.dto.LoginRequest;
import com.observa.dto.LoginResponseDto;

public interface IAuthService {

    LoginResponseDto login(LoginRequest request);
}
