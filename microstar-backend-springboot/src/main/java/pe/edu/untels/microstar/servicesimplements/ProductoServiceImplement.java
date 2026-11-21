package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.servicesinterfaces.IProductoService;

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
}
