package pe.edu.untels.microstar.securities;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final HorarioService horarioService;

    public JwtTokenService(JwtEncoder jwtEncoder, HorarioService horarioService) {
        this.jwtEncoder = jwtEncoder;
        this.horarioService = horarioService;
    }

    public String generarToken(String nombreUsuario, String rol, Instant emitido, Instant vence) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(nombreUsuario)
                .issuedAt(emitido)
                .expiresAt(vence)
                .claim("rol", rol)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS512).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public Instant calcularVencimiento(Instant emitido) {
        return horarioService.vencimiento(emitido);
    }
}
