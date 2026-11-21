package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// HU-08: el precio no puede ser negativo
public class PrecioDTO {

    @NotNull(message = "es obligatorio")
    @DecimalMin(value = "0.0", message = "no puede ser negativo")
    private BigDecimal precio;

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
