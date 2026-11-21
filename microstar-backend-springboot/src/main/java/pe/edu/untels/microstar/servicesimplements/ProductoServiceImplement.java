package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.exceptions.BusinessRuleException;
import pe.edu.untels.microstar.exceptions.ResourceNotFoundException;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.servicesinterfaces.IProductoService;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoServiceImplement implements IProductoService {

    private final IProductoRepository pR;

    public ProductoServiceImplement(IProductoRepository pR) {
        this.pR = pR;
    }

    @Override
    public List<Producto> list(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return pR.findAllByOrderByNombreAsc();
        }
        return pR.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByNombreAsc(buscar, buscar);
    }

    // HU-07: el codigo no se repite y el producto se crea con stock 0
    @Override
    public Producto insert(Producto producto) {
        if (pR.existsByCodigo(producto.getCodigo())) {
            throw new BusinessRuleException("Ya existe un producto con el código " + producto.getCodigo());
        }
        producto.setStock(0);
        return pR.save(producto);
    }

    // HU-06: si el producto no existe se informa con un mensaje claro
    @Override
    public Producto listId(Long id) {
        return pR.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    // HU-08: las ventas ya registradas conservan su precio porque detalle_venta guarda el precio aplicado
    @Override
    public Producto actualizarPrecio(Long id, BigDecimal precio) {
        Producto p = listId(id);
        p.setPrecio(precio);
        return pR.save(p);
    }
}
