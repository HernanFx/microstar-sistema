package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.AjusteDTO;
import pe.edu.untels.microstar.dtos.EntradaDTO;
import pe.edu.untels.microstar.dtos.SalidaDTO;
import pe.edu.untels.microstar.entities.MovimientoInventario;

import java.util.List;

public interface IMovimientoService {
    MovimientoInventario registrarEntrada(EntradaDTO dto);

    MovimientoInventario registrarSalida(SalidaDTO dto);

    MovimientoInventario registrarAjuste(AjusteDTO dto);

    List<MovimientoInventario> kardex(Long idProducto);
}
