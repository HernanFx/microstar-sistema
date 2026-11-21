package pe.edu.untels.microstar.dtos;

import java.time.Instant;

public class LoginResponseDTO {

    private String token;
    private String nombreUsuario;
    private String rol;
    private Instant vence;

    public LoginResponseDTO(String token, String nombreUsuario, String rol, Instant vence) {
        this.token = token;
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
        this.vence = vence;
    }

    public String getToken() {
        return token;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getRol() {
        return rol;
    }

    public Instant getVence() {
        return vence;
    }
}
