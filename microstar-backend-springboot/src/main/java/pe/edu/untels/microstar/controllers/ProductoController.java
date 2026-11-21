package pe.edu.untels.microstar.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.microstar.dtos.PrecioDTO;
import pe.edu.untels.microstar.dtos.ProductoDTO;
import pe.edu.untels.microstar.dtos.ProductoInsertDTO;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.securities.Roles;
import pe.edu.untels.microstar.servicesinterfaces.IProductoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final IProductoService pS;
    private final ModelMapper modelMapper;

    public ProductoController(IProductoService pS, ModelMapper modelMapper) {
        this.pS = pS;
        this.modelMapper = modelMapper;
    }

    // HU-05: listar los productos con su precio y stock (busqueda opcional por codigo o nombre)
    @GetMapping
    @PreAuthorize(Roles.TODOS)
    public ResponseEntity<List<ProductoDTO>> listar(@RequestParam(name = "buscar", required = false) String buscar) {
        List<ProductoDTO> lista = pS.list(buscar).stream()
                .map(p -> modelMapper.map(p, ProductoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    // HU-06: consultar el detalle de un producto
    @GetMapping("/{id}")
    @PreAuthorize(Roles.TODOS)
    public ResponseEntity<ProductoDTO> detalle(@PathVariable("id") Long id) {
        return ResponseEntity.ok(modelMapper.map(pS.listId(id), ProductoDTO.class));
    }

    // HU-08: modificar el precio (solo Administrador)
    @PatchMapping("/{id}/precio")
    @PreAuthorize(Roles.SOLO_ADMIN)
    public ResponseEntity<ProductoDTO> modificarPrecio(@PathVariable("id") Long id, @Valid @RequestBody PrecioDTO dto) {
        return ResponseEntity.ok(modelMapper.map(pS.actualizarPrecio(id, dto.getPrecio()), ProductoDTO.class));
    }

    // HU-07: registrar un producto nuevo (solo Administrador)
    @PostMapping
    @PreAuthorize(Roles.SOLO_ADMIN)
    public ResponseEntity<ProductoDTO> registrar(@Valid @RequestBody ProductoInsertDTO dto) {
        Producto p = new Producto(dto.getCodigo().trim(), dto.getNombre().trim(), dto.getPrecio(), dto.getStockMinimo());
        Producto creado = pS.insert(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(modelMapper.map(creado, ProductoDTO.class));
    }
}
