package com.smarttech.management.usuario.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearVendedorRequest(

    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9._-]{2,79}")
    String login,

    @NotBlank
    @Size(max = 120)
    String nombre,

    @NotBlank
    @Size(min = 12, max = 72)
    String password

) {

    @Override
    public String toString() {
        return "CrearVendedorRequest[login=" + login
                + ", password=REDACTED]";
    }
}