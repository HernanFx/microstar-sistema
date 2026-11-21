package pe.edu.untels.microstar.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.untels.microstar.entities.Producto;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Long> {

    // HU-05: busqueda por codigo o nombre, sin distinguir mayusculas
    List<Producto> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByNombreAsc(String codigo, String nombre);

    List<Producto> findAllByOrderByNombreAsc();

    boolean existsByCodigo(String codigo);

    // HU-10: productos cuyo stock es menor o igual a su stock minimo
    @Query("select p from Producto p where p.stock <= p.stockMinimo order by p.stock asc, p.nombre asc")
    List<Producto> findStockBajo();

    // HU-19 y ADR-05: bloquea la fila del producto hasta terminar la transaccion
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> findByIdParaActualizar(@Param("id") Long id);
}
