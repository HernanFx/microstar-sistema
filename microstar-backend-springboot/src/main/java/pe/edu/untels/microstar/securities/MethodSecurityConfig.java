package pe.edu.untels.microstar.securities;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

// Los @PreAuthorize (permisos por rol, HU-04) solo se aplican con app.seguridad.activa=true
@Configuration
@EnableMethodSecurity
@ConditionalOnProperty(name = "app.seguridad.activa", havingValue = "true")
public class MethodSecurityConfig {
}
