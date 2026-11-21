package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.entities.Producto;

import java.math.BigDecimal;
import java.util.List;

public interface IProductoService {
    List<Producto> list(String buscar);

    Producto insert(Producto producto);

    Producto listId(Long id);

    Producto actualizarPrecio(Long id, BigDecimal precio);
}
