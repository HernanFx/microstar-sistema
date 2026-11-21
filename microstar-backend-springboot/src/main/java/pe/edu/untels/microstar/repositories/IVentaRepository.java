package pe.edu.untels.microstar.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.untels.microstar.entities.Venta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IVentaRepository extends JpaRepository<Venta, Long> {

    // HU-17: de la mas reciente a la mas antigua, filtradas por fecha
    List<Venta> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    List<Venta> findByUsuarioNombreUsuarioAndFechaBetweenOrderByFechaDesc(String nombreUsuario, LocalDateTime desde, LocalDateTime hasta);

    // HU-20: bloquea la venta para que dos anulaciones simultaneas no devuelvan el stock dos veces
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.idVenta = :id")
    Optional<Venta> findByIdParaActualizar(@Param("id") Long id);
}
