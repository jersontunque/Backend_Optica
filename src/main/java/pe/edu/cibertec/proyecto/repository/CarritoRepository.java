package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Carrito;

import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Integer> {

    @Query("SELECT c FROM Carrito c WHERE c.idUsuario = :idUsuario AND c.estado = 'ACTIVO'")
    Optional<Carrito> findCarritoActivoByUsuario(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT COUNT(c) > 0 FROM Carrito c WHERE c.idUsuario = :idUsuario AND c.estado = 'ACTIVO'")
    boolean existeCarritoActivo(@Param("idUsuario") Integer idUsuario);
}