package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Cita;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    /**
     * Buscar cita por número
     */
    Optional<Cita> findByNumeroCita(String numeroCita);

    /**
     * Verificar si existe un número de cita
     */
    boolean existsByNumeroCita(String numeroCita);

    /**
     * Obtener todas las citas de un usuario
     */
    @Query("SELECT c FROM Cita c WHERE c.idUsuario = :idUsuario ORDER BY c.fechaCita DESC, c.horaCita DESC")
    List<Cita> findByUsuario(@Param("idUsuario") Integer idUsuario);

    /**
     * Obtener citas de un usuario por estado
     */
    @Query("SELECT c FROM Cita c WHERE c.idUsuario = :idUsuario AND c.estadoCita = :estado ORDER BY c.fechaCita, c.horaCita")
    List<Cita> findByUsuarioAndEstado(@Param("idUsuario") Integer idUsuario, @Param("estado") Cita.EstadoCita estado);

    /**
     * Verificar disponibilidad de horario en una sucursal
     */
    @Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.sucursal.idSucursal = :idSucursal " +
            "AND c.fechaCita = :fecha AND c.horaCita = :hora " +
            "AND c.estadoCita IN ('PROGRAMADA', 'CONFIRMADA')")
    boolean existeCitaEnHorario(@Param("idSucursal") Integer idSucursal,
                                @Param("fecha") LocalDate fecha,
                                @Param("hora") LocalTime hora);

    /**
     * Obtener citas programadas por sucursal y fecha
     */
    @Query("SELECT c FROM Cita c WHERE c.sucursal.idSucursal = :idSucursal " +
            "AND c.fechaCita = :fecha AND c.estadoCita IN ('PROGRAMADA', 'CONFIRMADA') " +
            "ORDER BY c.horaCita")
    List<Cita> findCitasPorSucursalYFecha(@Param("idSucursal") Integer idSucursal,
                                          @Param("fecha") LocalDate fecha);
}