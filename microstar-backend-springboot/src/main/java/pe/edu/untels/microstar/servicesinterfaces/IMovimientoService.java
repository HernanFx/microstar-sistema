package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.EntradaDTO;
import pe.edu.untels.microstar.dtos.SalidaDTO;
import pe.edu.untels.microstar.entities.MovimientoInventario;

public interface IMovimientoService {
    MovimientoInventario registrarEntrada(EntradaDTO dto);

    MovimientoInventario registrarSalida(SalidaDTO dto);
}
