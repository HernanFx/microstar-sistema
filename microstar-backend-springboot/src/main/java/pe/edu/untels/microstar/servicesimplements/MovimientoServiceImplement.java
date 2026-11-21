package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.microstar.dtos.EntradaDTO;
import pe.edu.untels.microstar.dtos.SalidaDTO;
import pe.edu.untels.microstar.entities.MovimientoInventario;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.entities.Proveedor;
import pe.edu.untels.microstar.exceptions.BusinessRuleException;
import pe.edu.untels.microstar.exceptions.ResourceNotFoundException;
import pe.edu.untels.microstar.repositories.IMovimientoInventarioRepository;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.repositories.IProveedorRepository;
import pe.edu.untels.microstar.securities.UsuarioActualService;
import pe.edu.untels.microstar.servicesinterfaces.IMovimientoService;

import java.time.LocalDateTime;

// ADR-06: toda variacion del stock queda registrada como un movimiento (kardex)
@Service
public class MovimientoServiceImplement implements IMovimientoService {

    private final IMovimientoInventarioRepository mR;
    private final IProductoRepository pR;
    private final IProveedorRepository provR;
    private final UsuarioActualService usuarioActual;

    public MovimientoServiceImplement(IMovimientoInventarioRepository mR, IProductoRepository pR,
                                      IProveedorRepository provR, UsuarioActualService usuarioActual) {
        this.mR = mR;
        this.pR = pR;
        this.provR = provR;
        this.usuarioActual = usuarioActual;
    }

    // HU-23: la entrada aumenta el stock
    @Override
    @Transactional
    public MovimientoInventario registrarEntrada(EntradaDTO dto) {
        Producto p = producto(dto.getIdProducto());
        Proveedor prov = proveedor(dto.getIdProveedor());
        return registrar(p, prov, "ENTRADA", dto.getCantidad(), null);
    }

    // HU-24: la salida no puede superar el stock disponible
    @Override
    @Transactional
    public MovimientoInventario registrarSalida(SalidaDTO dto) {
        Producto p = producto(dto.getIdProducto());
        if (dto.getCantidad() > p.getStock()) {
            throw new BusinessRuleException("La cantidad supera el stock disponible de " + p.getNombre()
                    + ". Unidades disponibles: " + p.getStock());
        }
        Proveedor prov = dto.getIdProveedor() == null ? null : proveedor(dto.getIdProveedor());
        return registrar(p, prov, "SALIDA", -dto.getCantidad(), dto.getMotivo().trim());
    }

    private MovimientoInventario registrar(Producto p, Proveedor prov, String tipo, int cantidad, String motivo) {
        p.setStock(p.getStock() + cantidad);
        pR.save(p);
        MovimientoInventario m = new MovimientoInventario();
        m.setProducto(p);
        m.setProveedor(prov);
        m.setUsuario(usuarioActual.obtener());
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setStockResultante(p.getStock());
        m.setMotivo(motivo);
        m.setFecha(LocalDateTime.now());
        return mR.save(m);
    }

    private Producto producto(Long id) {
        return pR.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    private Proveedor proveedor(Long id) {
        return provR.findById(id).orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id: " + id));
    }
}
