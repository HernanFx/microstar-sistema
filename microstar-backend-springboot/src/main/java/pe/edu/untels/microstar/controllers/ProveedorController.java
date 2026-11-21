package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.ConsultaRucDTO;
import pe.edu.untels.microstar.dtos.ProveedorDTO;
import pe.edu.untels.microstar.entities.Proveedor;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IProveedorService;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@PreAuthorize(Roles.ADMIN_ALMACEN)
public class ProveedorController {

    private final IProveedorService pS;
    private final ModelMapper modelMapper;

    public ProveedorController(IProveedorService pS, ModelMapper modelMapper) {
        this.pS = pS;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<List<ProveedorDTO>> listar() {
        return ResponseEntity.ok(pS.list().stream().map(p -> modelMapper.map(p, ProveedorDTO.class)).toList());
    }

    // HU-21: registrar proveedores
    @PostMapping
    public ResponseEntity<ProveedorDTO> registrar(@Valid @RequestBody ProveedorDTO dto) {
        Proveedor p = new Proveedor();
        p.setRuc(dto.getRuc());
        p.setRazonSocial(dto.getRazonSocial().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(modelMapper.map(pS.insert(p), ProveedorDTO.class));
    }

    // HU-22: consultar los datos del proveedor por RUC en la API externa
    @GetMapping("/ruc/{ruc}")
    public ResponseEntity<ConsultaRucDTO> consultarRuc(@PathVariable("ruc") String ruc) {
        return ResponseEntity.ok(pS.consultarRuc(ruc));
    }
}
