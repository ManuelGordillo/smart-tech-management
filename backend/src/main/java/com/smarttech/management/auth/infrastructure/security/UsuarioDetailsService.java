
package com.smarttech.management.auth.infrastructure.security;

import com.smarttech.management.usuario.domain.Usuario;
import com.smarttech.management.usuario.infrastructure.persistence.UsuarioRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login)
            throws UsernameNotFoundException {

        String loginNormalizado = login.trim()
                .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository
                .buscarPorLogin(loginNormalizado)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Credenciales incorrectas"
                    )
                );

        return User.withUsername(usuario.getLogin())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol().name())
                .disabled(!usuario.isActivo())
                .build();
    }
}
