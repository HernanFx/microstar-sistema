package pe.edu.untels.microstar.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.ProductoDTO;
import pe.edu.untels.microstar.dtos.ReporteVentasDTO;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IReporteService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final IReporteService rS;
    private final ModelMapper modelMapper;

    public ReporteController(IReporteService rS, ModelMapper modelMapper) {
        this.rS = rS;
        this.modelMapper = modelMapper;
    }

    // HU-10: productos con stock bajo (Administrador y Almacenero)
    @GetMapping("/stock-bajo")
    @PreAuthorize(Roles.ADMIN_ALMACEN)
    public ResponseEntity<List<ProductoDTO>> stockBajo() {
        return ResponseEntity.ok(rS.stockBajo().stream().map(p -> modelMapper.map(p, ProductoDTO.class)).toList());
    }

    // HU-26: reporte de ventas por periodo (solo Administrador)
    @GetMapping("/ventas")
    @PreAuthorize(Roles.SOLO_ADMIN)
    public ResponseEntity<ReporteVentasDTO> ventas(
            @RequestParam(name = "desde", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(rS.ventasPorPeriodo(desde, hasta));
    }
}
