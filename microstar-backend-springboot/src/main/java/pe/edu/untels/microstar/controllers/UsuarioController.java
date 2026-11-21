package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.UsuarioDTO;
import pe.edu.untels.microstar.dtos.UsuarioInsertDTO;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IUsuarioService;

import java.util.List;
import java.util.Map;

// HU-27: administrar usuarios y roles (solo Administrador)
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize(Roles.SOLO_ADMIN)
public class UsuarioController {

    private final IUsuarioService uS;

    public UsuarioController(IUsuarioService uS) {
        this.uS = uS;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar() {
        return ResponseEntity.ok(uS.list().stream().map(UsuarioDTO::de).toList());
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody UsuarioInsertDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDTO.de(uS.insert(dto)));
    }

    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioDTO> cambiarRol(@PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(UsuarioDTO.de(uS.cambiarRol(id, body.get("rol"))));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioDTO> cambiarEstado(@PathVariable("id") Long id, @RequestBody Map<String, Boolean> body) {
        return ResponseEntity.ok(UsuarioDTO.de(uS.cambiarEstado(id, Boolean.TRUE.equals(body.get("activo")))));
    }
}
