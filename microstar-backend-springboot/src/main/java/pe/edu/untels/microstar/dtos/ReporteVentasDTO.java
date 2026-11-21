package pe.edu.untels.microstar.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// HU-26: cantidad de ventas y monto total del periodo, en general y por vendedor
public class ReporteVentasDTO {

    private LocalDate desde;
    private LocalDate hasta;
    private long cantidadVentas;
    private BigDecimal montoTotal;
    private long ventasAnuladas;
    private List<PorVendedor> porVendedor;

    public ReporteVentasDTO(LocalDate desde, LocalDate hasta, long cantidadVentas, BigDecimal montoTotal,
                            long ventasAnuladas, List<PorVendedor> porVendedor) {
        this.desde = desde;
        this.hasta = hasta;
        this.cantidadVentas = cantidadVentas;
        this.montoTotal = montoTotal;
        this.ventasAnuladas = ventasAnuladas;
        this.porVendedor = porVendedor;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public long getCantidadVentas() {
        return cantidadVentas;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public long getVentasAnuladas() {
        return ventasAnuladas;
    }

    public List<PorVendedor> getPorVendedor() {
        return porVendedor;
    }

    public record PorVendedor(String vendedor, long cantidadVentas, BigDecimal montoTotal) {
    }
}
