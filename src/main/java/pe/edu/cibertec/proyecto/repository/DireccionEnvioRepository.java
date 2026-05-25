package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.DireccionEnvio;

import java.util.List;
import java.util.Optional;

@Repository
public interface DireccionEnvioRepository extends JpaRepository<DireccionEnvio, Integer> {

    @Query("SELECT d FROM DireccionEnvio d WHERE d.idUsuario = :idUsuario AND d.estado = true ORDER BY d.esPrincipal DESC, d.fechaCreacion DESC")
    List<DireccionEnvio> findByUsuario(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT d FROM DireccionEnvio d WHERE d.idUsuario = :idUsuario AND d.esPrincipal = true AND d.estado = true")
    Optional<DireccionEnvio> findDireccionPrincipal(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT COUNT(d) > 0 FROM DireccionEnvio d WHERE d.idUsuario = :idUsuario AND d.esPrincipal = true AND d.estado = true")
    boolean existeDireccionPrincipal(@Param("idUsuario") Integer idUsuario);
}