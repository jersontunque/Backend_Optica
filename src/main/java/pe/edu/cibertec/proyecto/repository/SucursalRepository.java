package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Sucursal;

import java.util.List;

@Repository
public interface SucursalRepository extends JpaRepository<Sucursal, Integer> {

    /**
     * Obtener todas las sucursales activas
     */
    List<Sucursal> findByEstadoTrue();

    /**
     * Buscar sucursales por distrito
     */
    List<Sucursal> findByDistritoAndEstadoTrue(String distrito);
}