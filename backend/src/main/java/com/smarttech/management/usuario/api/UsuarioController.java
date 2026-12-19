package com.smarttech.management.usuario.api;

import com.smarttech.management.usuario.application.UsuarioService;
import com.smarttech.management.usuario.application.dto.UsuarioResponse;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {

        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(usuarioService.listar());
    }
}