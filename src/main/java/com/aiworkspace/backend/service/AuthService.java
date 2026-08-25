package com.aiworkspace.backend.service;

import com.aiworkspace.backend.dto.*;
import com.aiworkspace.backend.entity.TokenBlacklist;
import com.aiworkspace.backend.entity.User;
import com.aiworkspace.backend.exception.AppException;
import com.aiworkspace.backend.repository.TokenBlacklistRepository;
import com.aiworkspace.backend.repository.UserRepository;
import com.aiworkspace.backend.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       TokenBlacklistRepository tokenBlacklistRepository,
                       JwtUtil jwtUtil,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AppException("EMAIL_EXISTS", "该邮箱已被注册");
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()));
        user = userRepository.save(user);

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());

        return AuthResponse.of(accessToken, refreshToken, user.getId(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AppException("INVALID_CREDENTIALS", "邮箱或密码错误"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AppException("INVALID_CREDENTIALS", "邮箱或密码错误");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());

        return AuthResponse.of(accessToken, refreshToken, user.getId(), user.getEmail());
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String token = request.refreshToken();

        if (!jwtUtil.isTokenValid(token)) {
            throw new AppException("TOKEN_INVALID", "Refresh Token 无效或已过期");
        }

        if (tokenBlacklistRepository.existsByToken(token)) {
            throw new AppException("TOKEN_INVALID", "Refresh Token 已被使用");
        }

        // Blacklist the old refresh token
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("TOKEN_INVALID", "用户不存在"));

        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(
                jwtUtil.getRefreshTokenExpiration() / 1000);
        tokenBlacklistRepository.save(new TokenBlacklist(token, expiresAt));

        // Generate new tokens
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());

        return AuthResponse.tokensOnly(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        String token = request.refreshToken();

        if (jwtUtil.isTokenValid(token)) {
            LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(
                    jwtUtil.getRefreshTokenExpiration() / 1000);
            tokenBlacklistRepository.save(new TokenBlacklist(token, expiresAt));
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserDto getMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("USER_NOT_FOUND", "用户不存在"));
        return new AuthResponse.UserDto(user.getId(), user.getEmail());
    }
}
