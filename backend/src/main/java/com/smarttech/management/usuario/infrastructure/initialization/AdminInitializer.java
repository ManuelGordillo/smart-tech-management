
package com.smarttech.management.usuario.infrastructure.initialization;

import com.smarttech.management.usuario.domain.Rol;
import com.smarttech.management.usuario.domain.Usuario;
import com.smarttech.management.usuario.infrastructure.persistence.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("initialize-admin")
public class AdminInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (usuarioRepository.count() > 0) {
            System.out.println(
                "Ya existen usuarios registrados."
            );
            return;
        }

        String password = System.getenv(
            "SMARTTECH_ADMIN_PASSWORD"
        );

        if (password == null
                || password.isBlank()
                || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8)
                    .length > 72) {

            throw new IllegalStateException(
                "La contraseña de inicialización no es válida."
            );
        }

        Usuario admin = new Usuario(
            "admin.demo",
            "Administrador de prueba",
            passwordEncoder.encode(password),
            Rol.ADMINISTRADOR
        );

        usuarioRepository.saveAndFlush(admin);

        System.out.println(
            "Administrador de prueba creado correctamente."
        );
    }
}
