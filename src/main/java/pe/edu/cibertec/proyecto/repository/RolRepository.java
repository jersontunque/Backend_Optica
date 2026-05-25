package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.proyecto.model.Rol;

public interface RolRepository extends JpaRepository<Rol, Integer> {}