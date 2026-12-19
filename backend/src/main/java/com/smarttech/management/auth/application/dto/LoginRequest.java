package com.smarttech.management.auth.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

    @NotBlank(message = "El usuario es obligatorio")
    @Size(max = 80)
    String login,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 72)
    String password

) {

    @Override
    public String toString() {
        return "LoginRequest[login=" + login
                + ", password=REDACTED]";
    }
}