package com.smarttech.management.usuario.application;

import com.smarttech.management.usuario.application.dto.UsuarioResponse;
import com.smarttech.management.usuario.domain.Usuario;
import com.smarttech.management.usuario.infrastructure.persistence.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {

        return usuarioRepository
                .findAll(Sort.by("id"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private UsuarioResponse toResponse(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNombre(),
                usuario.getRol().name(),
                usuario.isActivo()
        );
    }
}