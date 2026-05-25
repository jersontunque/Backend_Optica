package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.MarcaDTO;
import pe.edu.cibertec.proyecto.service.MarcaService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/marcas")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class MarcaController {

    private final MarcaService marcaService;

    /**
     * GET /api/marcas/activas
     */
    @GetMapping("/activas")
    public ResponseEntity<List<MarcaDTO>> obtenerMarcasActivas() {
        List<MarcaDTO> marcas = marcaService.obtenerTodasActivas();
        return ResponseEntity.ok(marcas);
    }

    /**
     * GET /api/marcas
     */
    @GetMapping
    public ResponseEntity<List<MarcaDTO>> obtenerTodasMarcas() {
        List<MarcaDTO> marcas = marcaService.obtenerTodas();
        return ResponseEntity.ok(marcas);
    }

    /**
     * GET /api/marcas/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<MarcaDTO> obtenerMarcaPorId(@PathVariable Integer id) {
        MarcaDTO marca = marcaService.obtenerPorId(id);
        return ResponseEntity.ok(marca);
    }

    /**
     * GET /api/marcas/con-productos
     */
    @GetMapping("/con-productos")
    public ResponseEntity<List<MarcaDTO>> obtenerMarcasConProductos() {
        List<MarcaDTO> marcas = marcaService.obtenerMarcasConProductos();
        return ResponseEntity.ok(marcas);
    }

    /**
     * POST /api/marcas
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearMarca(@Valid @RequestBody MarcaDTO marcaDTO) {
        try {
            MarcaDTO nuevaMarca = marcaService.crear(marcaDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca creada exitosamente");
            response.put("data", nuevaMarca);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PUT /api/marcas/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarMarca(
            @PathVariable Integer id,
            @Valid @RequestBody MarcaDTO marcaDTO) {
        try {
            MarcaDTO marcaActualizada = marcaService.actualizar(id, marcaDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca actualizada exitosamente");
            response.put("data", marcaActualizada);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/marcas/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarMarca(@PathVariable Integer id) {
        try {
            marcaService.eliminar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca eliminada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PATCH /api/marcas/{id}/activar
     */
    @PatchMapping("/{id}/activar")
    public ResponseEntity<Map<String, Object>> activarMarca(@PathVariable Integer id) {
        try {
            marcaService.activar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca activada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}