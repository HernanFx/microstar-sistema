package pe.edu.untels.microstar.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.microstar.entities.Venta;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IVentaRepository extends JpaRepository<Venta, Long> {

    // HU-17: de la mas reciente a la mas antigua, filtradas por fecha
    List<Venta> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    List<Venta> findByUsuarioNombreUsuarioAndFechaBetweenOrderByFechaDesc(String nombreUsuario, LocalDateTime desde, LocalDateTime hasta);
}
