package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// HU-23: producto, proveedor y cantidad mayor que 0
public class EntradaDTO {

    @NotNull(message = "es obligatorio")
    private Long idProducto;

    @NotNull(message = "es obligatorio")
    private Long idProveedor;

    @NotNull(message = "es obligatoria")
    @Min(value = 1, message = "debe ser mayor que 0")
    private Integer cantidad;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public Long getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
