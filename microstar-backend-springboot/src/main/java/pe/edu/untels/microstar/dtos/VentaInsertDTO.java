package pe.edu.untels.microstar.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

// HU-11 y HU-12: productos y cantidades de la venta. El precio NO se recibe: lo asigna el sistema (HU-13)
public class VentaInsertDTO {

    @NotEmpty(message = "la venta debe tener al menos un producto")
    private List<@Valid Linea> detalles = new ArrayList<>();

    public List<Linea> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<Linea> detalles) {
        this.detalles = detalles;
    }

    public static class Linea {

        @NotNull(message = "es obligatorio")
        private Long idProducto;

        @NotNull(message = "es obligatoria")
        @Min(value = 1, message = "debe ser un entero mayor que 0")
        private Integer cantidad;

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
    }
}
