package pe.edu.untels.microstar.exceptions;

// Dato con un valor no permitido (por ejemplo, un rol que no existe): responde 400
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String message) {
        super(message);
    }
}
