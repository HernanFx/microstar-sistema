package pe.edu.untels.microstar.integrations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import pe.edu.untels.microstar.dtos.ConsultaRucDTO;

import java.time.Duration;
import java.util.Map;

// ADR-07: adaptador de la API externa de consulta de RUC, con tiempo de espera de 3 segundos.
// Si la API no responde, no esta configurada o se alcanzo el limite del plan gratuito,
// se informa al usuario para que ingrese los datos manualmente (HU-22).
@Component
public class ConsultaRucClient {

    private static final Logger LOG = LoggerFactory.getLogger(ConsultaRucClient.class);

    private final String url;
    private final String token;
    private final RestClient restClient;

    public ConsultaRucClient(@Value("${app.ruc.url:}") String url, @Value("${app.ruc.token:}") String token) {
        this.url = url;
        this.token = token;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public ConsultaRucDTO consultar(String ruc) {
        return consultar(ruc, 1);
    }

    private ConsultaRucDTO consultar(String ruc, int intento) {
        String manual = " Ingrese la razón social manualmente.";
        if (url.isBlank() || token.isBlank()) {
            return new ConsultaRucDTO(false, ruc, null, "La consulta de RUC no está configurada." + manual);
        }
        try {
            // Con {ruc} en la URL se consulta por GET (Decolecta); si no, por POST con {"ruc": ...} (apiperu.dev)
            Map<?, ?> r = url.contains("{ruc}")
                    ? restClient.get().uri(url.replace("{ruc}", ruc))
                        .header("Authorization", "Bearer " + token)
                        .retrieve().body(Map.class)
                    : restClient.post().uri(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(Map.of("ruc", ruc))
                        .retrieve().body(Map.class);
            // Algunas APIs devuelven los datos dentro de "data"
            Map<?, ?> datos = r != null && r.get("data") instanceof Map<?, ?> d ? d : r;
            Object razon = datos == null ? null : primero(datos, "razonSocial", "razon_social", "nombre_o_razon_social", "nombre");
            if (razon == null) {
                return new ConsultaRucDTO(false, ruc, null, "No se encontraron datos para el RUC." + manual);
            }
            return new ConsultaRucDTO(true, ruc, razon.toString(), "Datos obtenidos de la API externa.");
        } catch (HttpClientErrorException.NotFound e) {
            return new ConsultaRucDTO(false, ruc, null, "El RUC no existe en SUNAT." + manual);
        } catch (HttpClientErrorException.TooManyRequests e) {
            return new ConsultaRucDTO(false, ruc, null, "Se alcanzó el límite de 100 consultas por mes." + manual);
        } catch (RuntimeException e) {
            // Un reintento: la primera conexion de una instancia nueva puede superar los 3 segundos
            if (intento < 2) {
                return consultar(ruc, intento + 1);
            }
            LOG.warn("Consulta de RUC {} fallida: {}", ruc, e.toString());
            return new ConsultaRucDTO(false, ruc, null, "La API de consulta de RUC no respondió." + manual);
        }
    }

    private Object primero(Map<?, ?> m, String... claves) {
        for (String c : claves) {
            if (m.get(c) != null) {
                return m.get(c);
            }
        }
        return null;
    }
}
