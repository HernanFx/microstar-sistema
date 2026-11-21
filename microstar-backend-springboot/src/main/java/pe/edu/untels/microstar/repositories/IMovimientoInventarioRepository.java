package pe.edu.untels.microstar.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.microstar.entities.MovimientoInventario;

import java.util.List;

@Repository
public interface IMovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    // HU-25: kardex del producto, del movimiento mas reciente al mas antiguo
    List<MovimientoInventario> findByProductoIdProductoOrderByIdMovimientoDesc(Long idProducto);
}
