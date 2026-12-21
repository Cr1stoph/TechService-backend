package com.techservice.backend.service;

import com.techservice.backend.dto.auth.AuthResponse;
import com.techservice.backend.dto.auth.LoginRequest;
import com.techservice.backend.dto.auth.RefreshResponse;
import com.techservice.backend.dto.auth.UserResponse;
import com.techservice.backend.entity.User;
import com.techservice.backend.exception.BusinessException;
import com.techservice.backend.repository.UserRepository;
import com.techservice.backend.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public LoginResult login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRole().name());
        ResponseCookie refreshCookie = refreshTokenService.createRefreshTokenCookie(user);

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessExpirationMs() / 1000)
                .user(toUserResponse(user))
                .build();

        return new LoginResult(response, refreshCookie);
    }

    public RefreshResult refresh(HttpServletRequest request) {
        String rawRefreshToken = refreshTokenService.extractRefreshToken(request)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "No se encontró refresh token"));

        User user = refreshTokenService.validateRefreshTokenAndGetUser(rawRefreshToken);
        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRole().name());
        ResponseCookie newRefreshCookie = refreshTokenService.createRefreshTokenCookie(user);

        RefreshResponse response = RefreshResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessExpirationMs() / 1000)
                .build();

        return new RefreshResult(response, newRefreshCookie);
    }

    public ResponseCookie logout(HttpServletRequest request) {
        refreshTokenService.extractRefreshToken(request).ifPresent(refreshTokenService::revokeRefreshToken);
        return refreshTokenService.clearRefreshTokenCookie();
    }

    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public record LoginResult(AuthResponse response, ResponseCookie refreshCookie) {}
    public record RefreshResult(RefreshResponse response, ResponseCookie refreshCookie) {}
}
