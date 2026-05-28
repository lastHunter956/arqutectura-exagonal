package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto;

public record LoginRequest(
    String email,
    String password) {}
