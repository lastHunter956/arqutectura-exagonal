package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.dto;

public record ClientePersistenceDto(
        String id,
        String name,
        String email,
        String password,
        String role,
        String status,
        String createdAt,
        String updatedAt,
        String calle,
        String barrio,
        String ciudad) {}
