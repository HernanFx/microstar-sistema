package pe.edu.untels.microstar.integrations;

import org.springframework.beans.factory.annotation.Value;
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
        String manual = " Ingrese la razón social manualmente.";
        if (url.isBlank() || token.isBlank()) {
            return new ConsultaRucDTO(false, ruc, null, "La consulta de RUC no está configurada." + manual);
        }
        try {
            Map<?, ?> r = restClient.get()
                    .uri(armarUrl(ruc))
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(Map.class);
            Object razon = r == null ? null : primero(r, "razonSocial", "razon_social", "nombre", "nombre_o_razon_social");
            if (razon == null) {
                return new ConsultaRucDTO(false, ruc, null, "No se encontraron datos para el RUC." + manual);
            }
            return new ConsultaRucDTO(true, ruc, razon.toString(), "Datos obtenidos de la API externa.");
        } catch (HttpClientErrorException.TooManyRequests e) {
            return new ConsultaRucDTO(false, ruc, null, "Se alcanzó el límite de 100 consultas por mes." + manual);
        } catch (RuntimeException e) {
            return new ConsultaRucDTO(false, ruc, null, "La API de consulta de RUC no respondió." + manual);
        }
    }

    // La URL puede traer {ruc} donde va el numero (por ejemplo ...?numero={ruc}); si no, se agrega al final
    private String armarUrl(String ruc) {
        if (url.contains("{ruc}")) {
            return url.replace("{ruc}", ruc);
        }
        return url.endsWith("/") ? url + ruc : url + "/" + ruc;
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
