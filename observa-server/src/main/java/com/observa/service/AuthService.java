package com.observa.service;

import com.observa.dto.LoginRequest;
import com.observa.dto.LoginResponseDto;
import com.observa.exception.InvalidCredentialsException;
import com.observa.security.JwtTokenIssuer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements IAuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenIssuer jwtTokenIssuer;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenIssuer jwtTokenIssuer) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenIssuer = jwtTokenIssuer;
    }

    @Override
    public LoginResponseDto login(LoginRequest request) {
        Authentication authenticated;
        try {
            authenticated = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        } catch (AuthenticationException ex) {
            // Same outcome for an unknown user and a wrong password.
            throw new InvalidCredentialsException();
        }

        JwtTokenIssuer.IssuedToken token = jwtTokenIssuer.issue(authenticated);
        return new LoginResponseDto(token.value(), TOKEN_TYPE, token.lifetime().toSeconds(), token.expiresAt());
    }
}
