package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// HU-07: codigo, nombre, precio y stock minimo obligatorios; precio y minimo no negativos
public class ProductoInsertDTO {

    @NotBlank(message = "es obligatorio")
    private String codigo;

    @NotBlank(message = "es obligatorio")
    private String nombre;

    @NotNull(message = "es obligatorio")
    @DecimalMin(value = "0.0", message = "no puede ser negativo")
    private BigDecimal precio;

    @NotNull(message = "es obligatorio")
    @Min(value = 0, message = "no puede ser negativo")
    private Integer stockMinimo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
}
