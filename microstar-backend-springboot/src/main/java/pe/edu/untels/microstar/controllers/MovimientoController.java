package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.EntradaDTO;
import pe.edu.untels.microstar.dtos.MovimientoDTO;
import pe.edu.untels.microstar.dtos.SalidaDTO;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IMovimientoService;

@RestController
@RequestMapping("/api/movimientos")
@PreAuthorize(Roles.ADMIN_ALMACEN)
public class MovimientoController {

    private final IMovimientoService mS;

    public MovimientoController(IMovimientoService mS) {
        this.mS = mS;
    }

    // HU-23: registrar la entrada de mercaderia
    @PostMapping("/entrada")
    public ResponseEntity<MovimientoDTO> entrada(@Valid @RequestBody EntradaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimientoDTO.de(mS.registrarEntrada(dto)));
    }

    // HU-24: registrar la salida de mercaderia (mermas o devoluciones)
    @PostMapping("/salida")
    public ResponseEntity<MovimientoDTO> salida(@Valid @RequestBody SalidaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimientoDTO.de(mS.registrarSalida(dto)));
    }
}
