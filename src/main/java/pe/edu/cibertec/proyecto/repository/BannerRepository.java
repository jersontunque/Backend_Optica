package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Banner;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Integer> {

    List<Banner> findByEstadoTrueOrderByOrdenAsc();

    @Query("SELECT b FROM Banner b WHERE b.estado = true " +
            "AND (b.fechaInicio IS NULL OR b.fechaInicio <= :fecha) " +
            "AND (b.fechaFin IS NULL OR b.fechaFin >= :fecha) " +
            "ORDER BY b.orden ASC")
    List<Banner> findBannersActivos(LocalDate fecha);
}