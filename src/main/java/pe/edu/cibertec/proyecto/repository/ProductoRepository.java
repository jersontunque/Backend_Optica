package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Producto;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    Page<Producto> findByEstadoTrue(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND LOWER(p.nombreProducto) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    Page<Producto> buscarPorNombre(@Param("nombre") String nombre, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.categoria.idCategoria = :idCategoria")
    Page<Producto> findByCategoria(@Param("idCategoria") Integer idCategoria, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.marca.idMarca = :idMarca")
    Page<Producto> findByMarca(@Param("idMarca") Integer idMarca, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.precioUnitario BETWEEN :precioMin AND :precioMax")
    Page<Producto> findByRangoPrecio(@Param("precioMin") BigDecimal precioMin,
                                     @Param("precioMax") BigDecimal precioMax,
                                     Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND LOWER(p.color) = LOWER(:color)")
    Page<Producto> findByColor(@Param("color") String color, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND LOWER(p.forma) = LOWER(:forma)")
    Page<Producto> findByForma(@Param("forma") String forma, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.genero = :genero")
    Page<Producto> findByGenero(@Param("genero") Producto.Genero genero, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.esDestacado = true")
    List<Producto> findProductosDestacados();

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.esNuevo = true ORDER BY p.fechaCreacion DESC")
    Page<Producto> findProductosNuevos(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.enPromocion = true AND p.precioDescuento IS NOT NULL")
    Page<Producto> findProductosEnPromocion(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.estado = true " +
            "AND (:nombre IS NULL OR LOWER(p.nombreProducto) LIKE LOWER(CONCAT('%', :nombre, '%'))) " +
            "AND (:idCategoria IS NULL OR p.categoria.idCategoria = :idCategoria) " +
            "AND (:idMarca IS NULL OR p.marca.idMarca = :idMarca) " +
            "AND (:precioMin IS NULL OR p.precioUnitario >= :precioMin) " +
            "AND (:precioMax IS NULL OR p.precioUnitario <= :precioMax) " +
            "AND (:color IS NULL OR LOWER(p.color) = LOWER(:color)) " +
            "AND (:forma IS NULL OR LOWER(p.forma) = LOWER(:forma)) " +
            "AND (:genero IS NULL OR p.genero = :genero)")
    Page<Producto> busquedaAvanzada(
            @Param("nombre") String nombre,
            @Param("idCategoria") Integer idCategoria,
            @Param("idMarca") Integer idMarca,
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax,
            @Param("color") String color,
            @Param("forma") String forma,
            @Param("genero") Producto.Genero genero,
            Pageable pageable
    );

    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.categoria.idCategoria = :idCategoria AND p.idProducto != :idProducto")
    List<Producto> findProductosRelacionados(@Param("idCategoria") Integer idCategoria,
                                             @Param("idProducto") Integer idProducto,
                                             Pageable pageable);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.estado = true AND p.categoria.idCategoria = :idCategoria")
    Long contarProductosPorCategoria(@Param("idCategoria") Integer idCategoria);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.estado = true AND p.marca.idMarca = :idMarca")
    Long contarProductosPorMarca(@Param("idMarca") Integer idMarca);

    @Query("SELECT DISTINCT p.color FROM Producto p WHERE p.estado = true AND p.color IS NOT NULL ORDER BY p.color")
    List<String> obtenerColoresDisponibles();

    @Query("SELECT DISTINCT p.forma FROM Producto p WHERE p.estado = true AND p.forma IS NOT NULL ORDER BY p.forma")
    List<String> obtenerFormasDisponibles();
}