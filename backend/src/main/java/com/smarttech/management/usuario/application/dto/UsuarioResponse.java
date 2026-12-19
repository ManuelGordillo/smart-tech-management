package com.smarttech.management.usuario.application.dto;

public record UsuarioResponse(
        Long id,
        String login,
        String nombre,
        String rol,
        boolean activo
) {
}