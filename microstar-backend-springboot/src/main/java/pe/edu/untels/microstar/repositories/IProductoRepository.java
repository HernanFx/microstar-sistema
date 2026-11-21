package pe.edu.untels.microstar.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.microstar.entities.Producto;

import java.util.List;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Long> {

    // HU-05: busqueda por codigo o nombre, sin distinguir mayusculas
    List<Producto> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByNombreAsc(String codigo, String nombre);

    List<Producto> findAllByOrderByNombreAsc();

    boolean existsByCodigo(String codigo);
}
