package pe.edu.untels.microstar.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// HU-21: el RUC debe tener 11 digitos y la razon social es obligatoria
public class ProveedorDTO {

    private Long idProveedor;

    @Pattern(regexp = "\\d{11}", message = "debe tener 11 dígitos")
    private String ruc;

    @NotBlank(message = "es obligatoria")
    private String razonSocial;

    public Long getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }
}
