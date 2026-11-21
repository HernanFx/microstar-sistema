package pe.edu.untels.microstar.dtos;

import pe.edu.untels.microstar.entities.DetalleVenta;
import pe.edu.untels.microstar.entities.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Venta armada a mano (CC-03), sin mapeo automatico
public class VentaDTO {

    private Long idVenta;
    private String numeroVenta;
    private LocalDateTime fecha;
    private BigDecimal total;
    private String estado;
    private String vendedor;
    private String motivoAnulacion;
    private LocalDateTime fechaAnulacion;
    private List<Linea> detalles;

    public static VentaDTO de(Venta v) {
        VentaDTO d = new VentaDTO();
        d.idVenta = v.getIdVenta();
        d.numeroVenta = v.getNumeroVenta();
        d.fecha = v.getFecha();
        d.total = v.getTotal();
        d.estado = v.getEstado();
        d.vendedor = v.getUsuario().getNombreUsuario();
        d.motivoAnulacion = v.getMotivoAnulacion();
        d.fechaAnulacion = v.getFechaAnulacion();
        d.detalles = v.getDetalles().stream().map(Linea::de).toList();
        return d;
    }

    public Long getIdVenta() {
        return idVenta;
    }

    public String getNumeroVenta() {
        return numeroVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public String getVendedor() {
        return vendedor;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public LocalDateTime getFechaAnulacion() {
        return fechaAnulacion;
    }

    public List<Linea> getDetalles() {
        return detalles;
    }

    public static class Linea {

        private Long idProducto;
        private String codigo;
        private String producto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;

        static Linea de(DetalleVenta dv) {
            Linea l = new Linea();
            l.idProducto = dv.getProducto().getIdProducto();
            l.codigo = dv.getProducto().getCodigo();
            l.producto = dv.getProducto().getNombre();
            l.cantidad = dv.getCantidad();
            l.precioUnitario = dv.getPrecioUnitario();
            l.subtotal = dv.getPrecioUnitario().multiply(BigDecimal.valueOf(dv.getCantidad()));
            return l;
        }

        public Long getIdProducto() {
            return idProducto;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getProducto() {
            return producto;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }
}
