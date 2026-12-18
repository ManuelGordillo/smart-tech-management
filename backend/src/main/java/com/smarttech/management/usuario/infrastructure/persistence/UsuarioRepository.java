/**
 *
 * @author MANUEL
 */

package com.smarttech.management.usuario.infrastructure.persistence;

import com.smarttech.management.usuario.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    @Query("""
        SELECT u FROM Usuario u
        WHERE LOWER(TRIM(u.login)) = :login
        """)
    Optional<Usuario> buscarPorLogin(
            @Param("login") String loginNormalizado
    );
}

