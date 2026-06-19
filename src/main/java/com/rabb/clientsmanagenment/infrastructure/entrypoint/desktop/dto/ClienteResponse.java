package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto;

public record ClienteResponse(
        String id,
        String name,
        String email,
        String role,
        String status,
        String calle,
        String barrio,
        String ciudad) {}
