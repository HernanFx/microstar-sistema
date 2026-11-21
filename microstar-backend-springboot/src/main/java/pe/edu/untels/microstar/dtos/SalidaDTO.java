package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// HU-24: producto, cantidad y motivo obligatorios; el proveedor es opcional (devoluciones)
public class SalidaDTO {

    @NotNull(message = "es obligatorio")
    private Long idProducto;

    @NotNull(message = "es obligatoria")
    @Min(value = 1, message = "debe ser mayor que 0")
    private Integer cantidad;

    @NotBlank(message = "es obligatorio")
    private String motivo;

    private Long idProveedor;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Long getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }
}
