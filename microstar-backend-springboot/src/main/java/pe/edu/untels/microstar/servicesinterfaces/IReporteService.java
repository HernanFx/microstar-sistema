package pe.edu.untels.microstar.servicesinterfaces;

import pe.edu.untels.microstar.dtos.ReporteVentasDTO;
import pe.edu.untels.microstar.entities.Producto;

import java.time.LocalDate;
import java.util.List;

public interface IReporteService {
    List<Producto> stockBajo();

    ReporteVentasDTO ventasPorPeriodo(LocalDate desde, LocalDate hasta);
}
