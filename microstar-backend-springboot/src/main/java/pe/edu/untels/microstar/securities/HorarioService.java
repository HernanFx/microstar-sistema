package pe.edu.untels.microstar.securities;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// HU-03: la sesion dura 5 horas, pero nunca pasa de las 23:00; se ingresa desde las 08:00
@Service
public class HorarioService {

    public static final long VALIDEZ_SEGUNDOS = 5 * 60 * 60;

    private final LocalTime inicio;
    private final LocalTime fin;
    private final ZoneId zona;

    public HorarioService(@Value("${app.horario.inicio}") String inicio,
                          @Value("${app.horario.fin}") String fin,
                          @Value("${app.zona-horaria}") String zona) {
        this.inicio = LocalTime.parse(inicio);
        this.fin = LocalTime.parse(fin);
        this.zona = ZoneId.of(zona);
    }

    public boolean dentroDelHorario(Instant momento) {
        LocalTime hora = momento.atZone(zona).toLocalTime();
        return !hora.isBefore(inicio) && hora.isBefore(fin);
    }

    public Instant vencimiento(Instant emitido) {
        Instant cincoHoras = emitido.plusSeconds(VALIDEZ_SEGUNDOS);
        ZonedDateTime cierre = emitido.atZone(zona).toLocalDate().atTime(fin).atZone(zona);
        return cincoHoras.isBefore(cierre.toInstant()) ? cincoHoras : cierre.toInstant();
    }

    public String mensajeFueraDeHorario() {
        return "El sistema atiende de " + inicio + " a " + fin + ". Intente nuevamente dentro de ese horario.";
    }
}
