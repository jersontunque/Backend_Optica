package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.ImagenProducto;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImagenProductoRepository extends JpaRepository<ImagenProducto, Integer> {

    @Query("SELECT i FROM ImagenProducto i WHERE i.producto.idProducto = :idProducto ORDER BY i.orden ASC")
    List<ImagenProducto> findByProductoOrderByOrden(@Param("idProducto") Integer idProducto);

    @Query("SELECT i FROM ImagenProducto i WHERE i.producto.idProducto = :idProducto AND i.esPrincipal = true")
    Optional<ImagenProducto> findImagenPrincipal(@Param("idProducto") Integer idProducto);

    void deleteByProductoIdProducto(Integer idProducto);
}