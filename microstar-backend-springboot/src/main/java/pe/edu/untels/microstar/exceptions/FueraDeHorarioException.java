package pe.edu.untels.microstar.exceptions;

// HU-03: intento de ingreso fuera del horario del sistema
public class FueraDeHorarioException extends RuntimeException {
    public FueraDeHorarioException(String message) {
        super(message);
    }
}
