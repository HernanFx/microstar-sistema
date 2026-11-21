package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// HU-09: cantidad contada no negativa y motivo obligatorio
public class AjusteDTO {

    @NotNull(message = "es obligatorio")
    private Long idProducto;

    @NotNull(message = "es obligatoria")
    @Min(value = 0, message = "no puede ser negativa")
    private Integer cantidadContada;

    @NotBlank(message = "es obligatorio")
    private String motivo;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getCantidadContada() {
        return cantidadContada;
    }

    public void setCantidadContada(Integer cantidadContada) {
        this.cantidadContada = cantidadContada;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
