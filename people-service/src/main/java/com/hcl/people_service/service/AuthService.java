package com.hcl.people_service.service;

import com.hcl.people_service.dto.*;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
