package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.AnulacionDTO;
import pe.edu.untels.microstar.dtos.VentaDTO;
import pe.edu.untels.microstar.dtos.VentaInsertDTO;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IVentaService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@PreAuthorize(Roles.ADMIN_VENTAS)
public class VentaController {

    private final IVentaService vS;

    public VentaController(IVentaService vS) {
        this.vS = vS;
    }

    // HU-11 a HU-16: registrar una venta
    @PostMapping
    public ResponseEntity<VentaDTO> registrar(@Valid @RequestBody VentaInsertDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(VentaDTO.de(vS.registrar(dto)));
    }

    // HU-18: detalle de una venta
    @GetMapping("/{id}")
    public ResponseEntity<VentaDTO> detalle(@PathVariable("id") Long id) {
        return ResponseEntity.ok(VentaDTO.de(vS.listId(id)));
    }

    // HU-17: historial de ventas, filtrable por fecha
    @GetMapping
    public ResponseEntity<List<VentaDTO>> listar(
            @RequestParam(name = "desde", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(vS.list(desde, hasta).stream().map(VentaDTO::de).toList());
    }

    // HU-20: anular una venta (solo Administrador; la regla del metodo reemplaza la de la clase)
    @PatchMapping("/{id}/anular")
    @PreAuthorize(Roles.SOLO_ADMIN)
    public ResponseEntity<VentaDTO> anular(@PathVariable("id") Long id, @Valid @RequestBody AnulacionDTO dto) {
        return ResponseEntity.ok(VentaDTO.de(vS.anular(id, dto.getMotivo())));
    }
}
