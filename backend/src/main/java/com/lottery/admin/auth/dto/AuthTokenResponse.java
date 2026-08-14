package com.lottery.admin.auth.dto;
public record AuthTokenResponse(String accessToken, String refreshToken, String tokenType, long accessTokenExpiresIn, UserAuthResponse user) { }
