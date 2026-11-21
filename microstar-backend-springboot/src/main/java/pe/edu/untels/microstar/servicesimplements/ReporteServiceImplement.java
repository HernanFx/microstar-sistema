package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.dtos.ReporteVentasDTO;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.entities.Venta;
import pe.edu.untels.microstar.exceptions.DatosInvalidosException;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.repositories.IVentaRepository;
import pe.edu.untels.microstar.servicesinterfaces.IReporteService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReporteServiceImplement implements IReporteService {

    private final IProductoRepository pR;
    private final IVentaRepository vR;

    public ReporteServiceImplement(IProductoRepository pR, IVentaRepository vR) {
        this.pR = pR;
        this.vR = vR;
    }

    // HU-10: stock menor o igual al stock minimo
    @Override
    public List<Producto> stockBajo() {
        return pR.findStockBajo();
    }

    // HU-26: las ventas anuladas se cuentan aparte y no suman al total
    @Override
    public ReporteVentasDTO ventasPorPeriodo(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = desde == null ? hoy.withDayOfMonth(1) : desde;
        LocalDate fin = hasta == null ? hoy : hasta;
        if (inicio.isAfter(fin)) {
            throw new DatosInvalidosException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        List<Venta> ventas = vR.findByFechaBetweenOrderByFechaDesc(inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay());

        long cantidad = 0;
        long anuladas = 0;
        BigDecimal total = BigDecimal.ZERO;
        Map<String, Long> cantidadPorVendedor = new TreeMap<>();
        Map<String, BigDecimal> montoPorVendedor = new TreeMap<>();
        for (Venta v : ventas) {
            if ("ANULADA".equals(v.getEstado())) {
                anuladas++;
                continue;
            }
            String vendedor = v.getUsuario().getNombreUsuario();
            cantidad++;
            total = total.add(v.getTotal());
            cantidadPorVendedor.merge(vendedor, 1L, Long::sum);
            montoPorVendedor.merge(vendedor, v.getTotal(), BigDecimal::add);
        }
        List<ReporteVentasDTO.PorVendedor> porVendedor = cantidadPorVendedor.keySet().stream()
                .map(n -> new ReporteVentasDTO.PorVendedor(n, cantidadPorVendedor.get(n), montoPorVendedor.get(n)))
                .toList();
        return new ReporteVentasDTO(inicio, fin, cantidad, total, anuladas, porVendedor);
    }
}
