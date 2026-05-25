package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Marca;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Integer> {

    List<Marca> findByEstadoTrue();

    Optional<Marca> findByNombreMarca(String nombreMarca);

    boolean existsByNombreMarca(String nombreMarca);

    @Query("SELECT m FROM Marca m WHERE m.estado = true AND SIZE(m.productos) > 0")
    List<Marca> findMarcasConProductos();
}