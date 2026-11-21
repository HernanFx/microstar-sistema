package pe.edu.untels.microstar.securities;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

// Convierte el rol guardado en el token en una autoridad de Spring Security
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String rol = jwt.getClaimAsString("rol");
        List<SimpleGrantedAuthority> authorities = (rol == null || rol.isBlank())
                ? List.of()
                : List.of(new SimpleGrantedAuthority(rol));
        return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    }
}
