package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.microstar.dtos.VentaInsertDTO;
import pe.edu.untels.microstar.entities.*;
import pe.edu.untels.microstar.exceptions.AccesoDenegadoException;
import pe.edu.untels.microstar.exceptions.BusinessRuleException;
import pe.edu.untels.microstar.exceptions.ResourceNotFoundException;
import pe.edu.untels.microstar.repositories.IMovimientoInventarioRepository;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.repositories.IVentaRepository;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.securities.UsuarioActualService;
import pe.edu.untels.microstar.servicesinterfaces.IVentaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class VentaServiceImplement implements IVentaService {

    private final IVentaRepository vR;
    private final IProductoRepository pR;
    private final IMovimientoInventarioRepository mR;
    private final UsuarioActualService usuarioActual;

    public VentaServiceImplement(IVentaRepository vR, IProductoRepository pR,
                                 IMovimientoInventarioRepository mR, UsuarioActualService usuarioActual) {
        this.vR = vR;
        this.pR = pR;
        this.mR = mR;
        this.usuarioActual = usuarioActual;
    }

    // HU-11 a HU-16: la venta, su detalle, el descuento de stock y los movimientos se guardan en una sola transaccion
    @Override
    @Transactional
    public Venta registrar(VentaInsertDTO dto) {
        // HU-11: si un producto se agrega dos veces, se suma su cantidad.
        // HU-19: los productos se recorren ordenados por id para bloquearlos siempre en el mismo orden
        Map<Long, Integer> cantidades = new TreeMap<>();
        dto.getDetalles().forEach(l -> cantidades.merge(l.getIdProducto(), l.getCantidad(), Integer::sum));

        Usuario vendedor = usuarioActual.obtener();
        LocalDateTime ahora = LocalDateTime.now();
        Venta venta = new Venta();
        venta.setNumeroVenta("TMP-" + UUID.randomUUID().toString().substring(0, 12));
        venta.setFecha(ahora);
        venta.setEstado("REGISTRADA");
        venta.setUsuario(vendedor);
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            // HU-19 y ADR-05: bloqueo de la fila del producto hasta confirmar la venta
            Producto p = pR.findByIdParaActualizar(e.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + e.getKey()));
            // HU-14: si un producto no alcanza, no se registra ninguna parte de la venta
            if (e.getValue() > p.getStock()) {
                throw new BusinessRuleException("Stock insuficiente para " + p.getNombre()
                        + ". Unidades disponibles: " + p.getStock());
            }
            // HU-13: el precio lo toma el sistema; el vendedor no lo envia
            DetalleVenta d = new DetalleVenta();
            d.setVenta(venta);
            d.setProducto(p);
            d.setCantidad(e.getValue());
            d.setPrecioUnitario(p.getPrecio());
            venta.getDetalles().add(d);
            total = total.add(p.getPrecio().multiply(BigDecimal.valueOf(e.getValue())));
        }
        venta.setTotal(total);
        vR.save(venta);
        // HU-16: numero unico de venta
        venta.setNumeroVenta(String.format("V-%06d", venta.getIdVenta()));

        // HU-15: descontar el stock y registrar el movimiento VENTA en el kardex
        for (DetalleVenta d : venta.getDetalles()) {
            Producto p = d.getProducto();
            p.setStock(p.getStock() - d.getCantidad());
            MovimientoInventario m = new MovimientoInventario();
            m.setProducto(p);
            m.setVenta(venta);
            m.setUsuario(vendedor);
            m.setTipo("VENTA");
            m.setCantidad(-d.getCantidad());
            m.setStockResultante(p.getStock());
            m.setFecha(ahora);
            mR.save(m);
        }
        return venta;
    }

    // HU-18: el Vendedor solo puede abrir sus propias ventas
    @Override
    public Venta listId(Long id) {
        Venta v = vR.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));
        if (usuarioActual.sesionConRol(Roles.VENDEDOR)
                && !v.getUsuario().getNombreUsuario().equals(usuarioActual.obtener().getNombreUsuario())) {
            throw new AccesoDenegadoException("Solo puede consultar sus propias ventas.");
        }
        return v;
    }

    // HU-17: el Administrador ve todas las ventas y el Vendedor solo las propias
    @Override
    public List<Venta> list(LocalDate desde, LocalDate hasta) {
        LocalDateTime inicio = (desde == null ? LocalDate.of(2000, 1, 1) : desde).atStartOfDay();
        LocalDateTime fin = (hasta == null ? LocalDate.now() : hasta).plusDays(1).atStartOfDay();
        if (usuarioActual.sesionConRol(Roles.VENDEDOR)) {
            return vR.findByUsuarioNombreUsuarioAndFechaBetweenOrderByFechaDesc(usuarioActual.obtener().getNombreUsuario(), inicio, fin);
        }
        return vR.findByFechaBetweenOrderByFechaDesc(inicio, fin);
    }

    // HU-20: la venta pasa a ANULADA, el stock se restituye y el kardex registra el movimiento ANULACION
    @Override
    @Transactional
    public Venta anular(Long id, String motivo) {
        Venta v = vR.findByIdParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));
        if ("ANULADA".equals(v.getEstado())) {
            throw new BusinessRuleException("La venta " + v.getNumeroVenta() + " ya fue anulada.");
        }
        Usuario admin = usuarioActual.obtener();
        LocalDateTime ahora = LocalDateTime.now();
        v.setEstado("ANULADA");
        v.setMotivoAnulacion(motivo.trim());
        v.setFechaAnulacion(ahora);

        // mismo orden de bloqueo que el registro de ventas (HU-19)
        Map<Long, Integer> cantidades = new TreeMap<>();
        v.getDetalles().forEach(d -> cantidades.merge(d.getProducto().getIdProducto(), d.getCantidad(), Integer::sum));
        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            Producto p = pR.findByIdParaActualizar(e.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + e.getKey()));
            p.setStock(p.getStock() + e.getValue());
            MovimientoInventario m = new MovimientoInventario();
            m.setProducto(p);
            m.setVenta(v);
            m.setUsuario(admin);
            m.setTipo("ANULACION");
            m.setCantidad(e.getValue());
            m.setStockResultante(p.getStock());
            m.setMotivo(motivo.trim());
            m.setFecha(ahora);
            mR.save(m);
        }
        return v;
    }
}
