package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.VentaInsertDTO;
import pe.edu.untels.microstar.entities.Venta;

import java.time.LocalDate;
import java.util.List;

public interface IVentaService {
    Venta registrar(VentaInsertDTO dto);

    List<Venta> list(LocalDate desde, LocalDate hasta);

    Venta listId(Long id);

    Venta anular(Long id, String motivo);
}
