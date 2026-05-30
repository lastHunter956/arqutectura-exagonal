package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.entity;

public record ClienteEntity(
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
        String ciudad
) {}