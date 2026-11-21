package pe.edu.untels.microstar.dtos;

import pe.edu.untels.microstar.entities.Usuario;

// Datos del usuario que se muestran; nunca incluye la contrasena
public class UsuarioDTO {

    private Long idUsuario;
    private String nombreUsuario;
    private String nombreCompleto;
    private String rol;
    private Boolean activo;

    public static UsuarioDTO de(Usuario u) {
        UsuarioDTO d = new UsuarioDTO();
        d.idUsuario = u.getIdUsuario();
        d.nombreUsuario = u.getNombreUsuario();
        d.nombreCompleto = u.getNombreCompleto();
        d.rol = u.getRol().getNombre();
        d.activo = u.getActivo();
        return d;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public Boolean getActivo() {
        return activo;
    }
}
