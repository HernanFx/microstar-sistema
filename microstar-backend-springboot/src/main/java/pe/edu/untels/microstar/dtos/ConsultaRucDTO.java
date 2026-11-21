package pe.edu.untels.microstar.dtos;

// HU-22: resultado de la consulta a la API externa de RUC
public class ConsultaRucDTO {

    private boolean disponible;
    private String ruc;
    private String razonSocial;
    private String mensaje;

    public ConsultaRucDTO(boolean disponible, String ruc, String razonSocial, String mensaje) {
        this.disponible = disponible;
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.mensaje = mensaje;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getMensaje() {
        return mensaje;
    }
}
