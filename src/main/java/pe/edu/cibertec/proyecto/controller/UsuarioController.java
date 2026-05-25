package pe.edu.cibertec.proyecto.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.model.Usuario;
import pe.edu.cibertec.proyecto.service.ServicioUsuarios;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final ServicioUsuarios servicioUsuarios;

    public UsuarioController(ServicioUsuarios servicioUsuarios) {
        this.servicioUsuarios = servicioUsuarios;
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> perfil(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = servicioUsuarios.obtenerPorEmail(email); // <-- CAMBIO

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "id", usuario.getIdUsuario(),
                "nombres", usuario.getNombres(),
                "apellidos", usuario.getApellidos(),
                "email", usuario.getEmail(),
                "telefono", usuario.getTelefono(),
                "tipoDocumento", usuario.getTipoDocumento(),
                "documentoIdentidad", usuario.getDocumentoIdentidad(),
                "fechaNacimiento", usuario.getFechaNacimiento(),
                "rol", usuario.getRol().getNombreRol()
        ));
    }

    @PutMapping("/perfil")
    public ResponseEntity<?> actualizarPerfil(Authentication authentication,
                                              @RequestBody Map<String, Object> datosActualizados) {
        String email = authentication.getName();
        Usuario usuario = servicioUsuarios.obtenerPorEmail(email); // <-- CAMBIO

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        if (datosActualizados.containsKey("nombres")) {
            usuario.setNombres((String) datosActualizados.get("nombres"));
        }
        if (datosActualizados.containsKey("apellidos")) {
            usuario.setApellidos((String) datosActualizados.get("apellidos"));
        }
        if (datosActualizados.containsKey("telefono")) {
            usuario.setTelefono((String) datosActualizados.get("telefono"));
        }
        if (datosActualizados.containsKey("fechaNacimiento")) {
            String fechaStr = (String) datosActualizados.get("fechaNacimiento");
            LocalDate fecha = LocalDate.parse(fechaStr, DateTimeFormatter.ISO_DATE);
            usuario.setFechaNacimiento(fecha);
        }

        servicioUsuarios.guardar(usuario);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Perfil actualizado correctamente",
                "usuario", Map.of(
                        "id", usuario.getIdUsuario(),
                        "nombres", usuario.getNombres(),
                        "apellidos", usuario.getApellidos(),
                        "email", usuario.getEmail(),
                        "telefono", usuario.getTelefono(),
                        "tipoDocumento", usuario.getTipoDocumento(),
                        "documentoIdentidad", usuario.getDocumentoIdentidad(),
                        "fechaNacimiento", usuario.getFechaNacimiento(),
                        "rol", usuario.getRol().getNombreRol()
                )
        ));
    }
}
