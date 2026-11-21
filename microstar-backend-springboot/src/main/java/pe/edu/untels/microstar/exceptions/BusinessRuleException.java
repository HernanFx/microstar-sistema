package pe.edu.untels.microstar.exceptions;

// Regla de negocio incumplida (por ejemplo, stock insuficiente): responde 409
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
