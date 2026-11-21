package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// HU-20: el Administrador debe indicar el motivo de la anulacion
public class AnulacionDTO {

    @NotBlank(message = "es obligatorio")
    @Size(max = 200, message = "admite hasta 200 caracteres")
    private String motivo;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
