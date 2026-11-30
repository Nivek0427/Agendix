package com.agendix.service;

import com.agendix.dto.request.LoginRequest;
import com.agendix.dto.response.LoginResponse;
import com.agendix.dto.response.UsuarioResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UsuarioResponse currentUser();
}
