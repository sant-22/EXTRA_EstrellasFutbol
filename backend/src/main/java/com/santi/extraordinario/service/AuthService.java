package com.santi.extraordinario.service;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.dto.AuthLoginRequest;
import com.santi.extraordinario.dto.AuthResponse;
import com.santi.extraordinario.dto.CurrentUserResponse;

public interface AuthService {

    AuthResponse login(AuthLoginRequest request);

    AppUser requireUser(String token);

    CurrentUserResponse toCurrentUserResponse(AppUser user);
}