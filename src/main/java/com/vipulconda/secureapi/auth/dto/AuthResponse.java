package com.vipulconda.secureapi.auth.dto;

public record AuthResponse(String token, String email, String role) {}
