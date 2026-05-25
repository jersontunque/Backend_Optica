package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.TipoServicio;

import java.util.List;

@Repository
public interface TipoServicioRepository extends JpaRepository<TipoServicio, Integer> {

    /**
     * Obtener todos los tipos de servicio activos
     */
    List<TipoServicio> findByEstadoTrue();
}