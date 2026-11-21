package pe.edu.untels.microstar.exceptions;

// El usuario no puede ver este recurso (por ejemplo, la venta de otro vendedor): responde 403
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String message) {
        super(message);
    }
}
