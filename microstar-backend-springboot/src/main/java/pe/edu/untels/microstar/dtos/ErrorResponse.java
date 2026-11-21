package pe.edu.untels.microstar.dtos;

import java.time.LocalDateTime;

public class ErrorResponse {

    private int status;
    private String mensaje;
    private String ruta;
    private LocalDateTime fecha = LocalDateTime.now();

    public ErrorResponse(int status, String mensaje, String ruta) {
        this.status = status;
        this.mensaje = mensaje;
        this.ruta = ruta;
    }

    public int getStatus() {
        return status;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getRuta() {
        return ruta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
