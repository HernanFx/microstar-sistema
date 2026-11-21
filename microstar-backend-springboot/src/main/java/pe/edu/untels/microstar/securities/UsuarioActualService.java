package pe.edu.untels.microstar.securities;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.entities.Usuario;
import pe.edu.untels.microstar.exceptions.ResourceNotFoundException;
import pe.edu.untels.microstar.repositories.IUsuarioRepository;

// Obtiene el usuario de la sesion. En modo pruebas usa el usuario definido en app.usuario-pruebas
@Service
public class UsuarioActualService {

    private final IUsuarioRepository usuarioRepository;

    @Value("${app.usuario-pruebas}")
    private String usuarioPruebas;

    public UsuarioActualService(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario obtener() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        String nombre = (a == null || a instanceof AnonymousAuthenticationToken) ? usuarioPruebas : a.getName();
        return usuarioRepository.findByNombreUsuario(nombre)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + nombre));
    }

    // Verdadero solo si la sesion tiene ese rol (en modo pruebas no hay rol)
    public boolean sesionConRol(String rol) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals(rol));
    }
}
