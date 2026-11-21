package pe.edu.untels.microstar.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.microstar.dtos.ProductoDTO;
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
    public ResponseEntity<List<ProductoDTO>> listar(@RequestParam(name = "buscar", required = false) String buscar) {
        List<ProductoDTO> lista = pS.list(buscar).stream()
                .map(p -> modelMapper.map(p, ProductoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
