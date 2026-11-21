package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.entities.Producto;

import java.util.List;

public interface IProductoService {
    List<Producto> list(String buscar);

    Producto insert(Producto producto);
}
