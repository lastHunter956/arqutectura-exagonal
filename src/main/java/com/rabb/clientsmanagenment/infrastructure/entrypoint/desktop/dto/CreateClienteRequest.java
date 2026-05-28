package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto;

public record CreateClienteRequest(
    String id,
    String name,
    String email,
    String password,
    String role) {}
