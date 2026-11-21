package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.ConsultaRucDTO;
import pe.edu.untels.microstar.entities.Proveedor;

import java.util.List;

public interface IProveedorService {
    List<Proveedor> list();

    Proveedor insert(Proveedor proveedor);

    ConsultaRucDTO consultarRuc(String ruc);
}
