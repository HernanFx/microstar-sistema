package pe.edu.untels.microstar.servicesimplements;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.dtos.UsuarioInsertDTO;
import pe.edu.untels.microstar.entities.Rol;
import pe.edu.untels.microstar.entities.Usuario;
import pe.edu.untels.microstar.exceptions.BusinessRuleException;
import pe.edu.untels.microstar.exceptions.DatosInvalidosException;
import pe.edu.untels.microstar.exceptions.ResourceNotFoundException;
import pe.edu.untels.microstar.repositories.IRolRepository;
import pe.edu.untels.microstar.repositories.IUsuarioRepository;
import pe.edu.untels.microstar.servicesinterfaces.IUsuarioService;

import java.util.List;

@Service
public class UsuarioServiceImplement implements IUsuarioService {

    private final IUsuarioRepository uR;
    private final IRolRepository rR;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImplement(IUsuarioRepository uR, IRolRepository rR, PasswordEncoder passwordEncoder) {
        this.uR = uR;
        this.rR = rR;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<Usuario> list() {
        return uR.findAll();
    }

    // HU-27: nombre unico, rol valido y contrasena cifrada (RNF-02)
    @Override
    public Usuario insert(UsuarioInsertDTO dto) {
        if (uR.existsByNombreUsuario(dto.getNombreUsuario().trim())) {
            throw new BusinessRuleException("Ya existe el usuario " + dto.getNombreUsuario().trim());
        }
        Usuario u = new Usuario();
        u.setNombreUsuario(dto.getNombreUsuario().trim());
        u.setNombreCompleto(dto.getNombreCompleto().trim());
        u.setContrasenaHash(passwordEncoder.encode(dto.getContrasena()));
        u.setRol(rol(dto.getRol()));
        u.setActivo(true);
        return uR.save(u);
    }

    @Override
    public Usuario cambiarRol(Long id, String rol) {
        Usuario u = usuario(id);
        u.setRol(rol(rol));
        return uR.save(u);
    }

    // HU-27: un usuario deshabilitado no puede iniciar sesion y su historial se conserva
    @Override
    public Usuario cambiarEstado(Long id, boolean activo) {
        Usuario u = usuario(id);
        u.setActivo(activo);
        return uR.save(u);
    }

    private Rol rol(String nombre) {
        return rR.findByNombre(nombre == null ? "" : nombre.trim().toUpperCase())
                .orElseThrow(() -> new DatosInvalidosException("Rol no válido. Use ADMINISTRADOR, VENDEDOR o ALMACENERO."));
    }

    private Usuario usuario(Long id) {
        return uR.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }
}
