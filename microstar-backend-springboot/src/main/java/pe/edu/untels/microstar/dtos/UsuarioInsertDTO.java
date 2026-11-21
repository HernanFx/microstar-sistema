package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// HU-27: nombre de usuario unico, contrasena y rol valido
public class UsuarioInsertDTO {

    @NotBlank(message = "es obligatorio")
    private String nombreUsuario;

    @NotBlank(message = "es obligatorio")
    private String nombreCompleto;

    // RNF-02: contrasena de al menos 6 caracteres
    @Size(min = 6, message = "debe tener al menos 6 caracteres")
    private String contrasena;

    @NotBlank(message = "es obligatorio")
    private String rol;

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
