package com.edu.one.test.Domain.services;


import com.edu.one.test.Application.dto.RequestDto.LoginRequestDto;
import com.edu.one.test.Application.dto.RequestDto.RefreshTokenRequestDto;
import com.edu.one.test.Application.dto.RequestDto.RegisterRequestDto;
import com.edu.one.test.Application.dto.responseDto.LoginResponseDto;
import com.edu.one.test.Application.dto.responseDto.UserResponseDto;
import com.edu.one.test.Application.security.jwt.JwtTokenProvider;
import com.edu.one.test.Domain.entities.RefreshToken;
import com.edu.one.test.Domain.entities.User;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    public LoginResponseDto authenticateUser(LoginRequestDto loginRequest) {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String accessToken = tokenProvider.generateAccessToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(authentication.getName());

            User user = userService.findByUsername(authentication.getName());

            // Save refresh token to database
            RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user.getId());

            UserResponseDto userResponse = mapToUserResponse(user);

            return LoginResponseDto.builder()
                    .accessToken(accessToken)
                    .refreshToken(savedRefreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(3600000L)
                    .user(userResponse)
                    .build();
    }

    public LoginResponseDto refreshToken(RefreshTokenRequestDto request) {
        String requestRefreshToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenService.findByToken(requestRefreshToken);
        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        String newAccessToken = tokenProvider.generateAccessToken(
                new UsernamePasswordAuthenticationToken(user.getUsername(), null)
        );

        UserResponseDto userResponse = mapToUserResponse(user);

        return LoginResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(requestRefreshToken)
                .tokenType("Bearer")
                .expiresIn(3600000L)
                .user(userResponse)
                .build();
    }

    public UserResponseDto registerUser(RegisterRequestDto registerRequest) {
        User user = userService.registerUser(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                registerRequest.getPassword(),
                registerRequest.getFullName()
        );

        return mapToUserResponse(user);
    }

    public void logout(Long userId) {
        refreshTokenService.deleteByUserId(userId);
    }

    private UserResponseDto mapToUserResponse(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .build();
    }
}
