package pe.edu.untels.microstar.dtos;

import pe.edu.untels.microstar.entities.MovimientoInventario;

import java.time.LocalDateTime;

// Movimiento de inventario tal como se muestra en pantalla y en el kardex
public class MovimientoDTO {

    private Long idMovimiento;
    private String tipo;
    private Long idProducto;
    private String producto;
    private Integer cantidad;
    private Integer stockResultante;
    private String usuario;
    private String proveedor;
    private String motivo;
    private String numeroVenta;
    private LocalDateTime fecha;

    public static MovimientoDTO de(MovimientoInventario m) {
        MovimientoDTO d = new MovimientoDTO();
        d.idMovimiento = m.getIdMovimiento();
        d.tipo = m.getTipo();
        d.idProducto = m.getProducto().getIdProducto();
        d.producto = m.getProducto().getNombre();
        d.cantidad = m.getCantidad();
        d.stockResultante = m.getStockResultante();
        d.usuario = m.getUsuario().getNombreUsuario();
        d.proveedor = m.getProveedor() != null ? m.getProveedor().getRazonSocial() : null;
        d.motivo = m.getMotivo();
        d.numeroVenta = m.getVenta() != null ? m.getVenta().getNumeroVenta() : null;
        d.fecha = m.getFecha();
        return d;
    }

    public Long getIdMovimiento() {
        return idMovimiento;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public String getProducto() {
        return producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public Integer getStockResultante() {
        return stockResultante;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getProveedor() {
        return proveedor;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getNumeroVenta() {
        return numeroVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
