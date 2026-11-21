package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.UsuarioInsertDTO;
import pe.edu.untels.microstar.entities.Usuario;

import java.util.List;

public interface IUsuarioService {
    List<Usuario> list();

    Usuario insert(UsuarioInsertDTO dto);

    Usuario cambiarRol(Long id, String rol);

    Usuario cambiarEstado(Long id, boolean activo);
}
