package com.blessy.digital_wallet.security;

public record LoginResponse(String token, String tokenType, long expiresInSeconds) {
}