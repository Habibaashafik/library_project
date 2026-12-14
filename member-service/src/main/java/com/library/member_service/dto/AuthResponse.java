package com.library.member_service.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds, UserResponse user) { }
