package com.smarttech.management.usuario.infrastructure.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioUbicacionJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public UsuarioUbicacionJdbcRepository(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int asignarTiendas(Long usuarioId) {

        return jdbcTemplate.update("""
            INSERT INTO app.usuario_ubicacion (
                usuario_id,
                ubicacion_id,
                activa
            )
            SELECT
                ?,
                u.id,
                TRUE
            FROM app.ubicacion u
            WHERE u.codigo IN (?, ?)
              AND u.tipo = 'TIENDA'
              AND u.activa = TRUE
            """,
            usuarioId,
            "T01",
            "T02"
        );
    }
}
