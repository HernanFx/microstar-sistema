package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.microstar.dtos.LoginRequestDTO;
import pe.edu.untels.microstar.dtos.LoginResponseDTO;
import pe.edu.untels.microstar.exceptions.FueraDeHorarioException;
import pe.edu.untels.microstar.securities.HorarioService;
import pe.edu.untels.microstar.securities.JwtTokenService;

import java.time.Instant;

// HU-01: inicio de sesion con usuario y contrasena
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final HorarioService horarioService;

    @Value("${app.seguridad.activa}")
    private boolean seguridadActiva;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenService jwtTokenService, HorarioService horarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.horarioService = horarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        Instant ahora = Instant.now();
        // HU-03: fuera del horario no se permite ingresar (solo con la seguridad activa)
        if (seguridadActiva && !horarioService.dentroDelHorario(ahora)) {
            throw new FueraDeHorarioException(horarioService.mensajeFueraDeHorario());
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getNombreUsuario(), request.getContrasena()));
        UserDetails usuario = (UserDetails) authentication.getPrincipal();
        String rol = usuario.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElse("");
        Instant vence = jwtTokenService.calcularVencimiento(ahora);
        String token = jwtTokenService.generarToken(usuario.getUsername(), rol, ahora, vence);
        return ResponseEntity.ok(new LoginResponseDTO(token, usuario.getUsername(), rol, vence));
    }
}
