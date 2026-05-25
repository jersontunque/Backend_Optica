package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.DetalleCarrito;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetalleCarritoRepository extends JpaRepository<DetalleCarrito, Integer> {

    @Query("SELECT d FROM DetalleCarrito d WHERE d.carrito.idCarrito = :idCarrito")
    List<DetalleCarrito> findByCarritoId(@Param("idCarrito") Integer idCarrito);

    @Query("SELECT d FROM DetalleCarrito d WHERE d.carrito.idCarrito = :idCarrito AND d.producto.idProducto = :idProducto")
    Optional<DetalleCarrito> findByCarritoAndProducto(
            @Param("idCarrito") Integer idCarrito,
            @Param("idProducto") Integer idProducto
    );

    void deleteByCarritoIdCarrito(Integer idCarrito);
}