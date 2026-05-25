package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.DireccionEnvioDTO;
import pe.edu.cibertec.proyecto.service.DireccionEnvioService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/direcciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DireccionEnvioController {

    private final DireccionEnvioService direccionEnvioService;

    /**
     * GET /api/direcciones/usuario/{idUsuario}
     */
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<DireccionEnvioDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
        List<DireccionEnvioDTO> direcciones = direccionEnvioService.obtenerPorUsuario(idUsuario);
        return ResponseEntity.ok(direcciones);
    }

    /**
     * GET /api/direcciones/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<DireccionEnvioDTO> obtenerPorId(@PathVariable Integer id) {
        DireccionEnvioDTO direccion = direccionEnvioService.obtenerPorId(id);
        return ResponseEntity.ok(direccion);
    }

    /**
     * GET /api/direcciones/usuario/{idUsuario}/principal
     */
    @GetMapping("/usuario/{idUsuario}/principal")
    public ResponseEntity<DireccionEnvioDTO> obtenerDireccionPrincipal(@PathVariable Integer idUsuario) {
        DireccionEnvioDTO direccion = direccionEnvioService.obtenerDireccionPrincipal(idUsuario);
        if (direccion != null) {
            return ResponseEntity.ok(direccion);
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/direcciones
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody DireccionEnvioDTO direccionDTO) {
        try {
            DireccionEnvioDTO nuevaDireccion = direccionEnvioService.crear(direccionDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dirección creada exitosamente");
            response.put("data", nuevaDireccion);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PUT /api/direcciones/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody DireccionEnvioDTO direccionDTO) {
        try {
            DireccionEnvioDTO direccionActualizada = direccionEnvioService.actualizar(id, direccionDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dirección actualizada exitosamente");
            response.put("data", direccionActualizada);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/direcciones/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(
            @PathVariable Integer id,
            @RequestParam Integer idUsuario) {
        try {
            direccionEnvioService.eliminar(id, idUsuario);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dirección eliminada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PATCH /api/direcciones/{id}/principal
     */
    @PatchMapping("/{id}/principal")
    public ResponseEntity<Map<String, Object>> establecerComoPrincipal(
            @PathVariable Integer id,
            @RequestParam Integer idUsuario) {
        try {
            direccionEnvioService.establecerComoPrincipal(id, idUsuario);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dirección establecida como principal");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}