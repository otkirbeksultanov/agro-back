package com.internal.agro.service;

import com.internal.agro.request.AuthRequest;
import com.internal.agro.request.RegisterRequest;
import com.internal.agro.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
}
