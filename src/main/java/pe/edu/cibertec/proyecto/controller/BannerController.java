package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.BannerDTO;
import pe.edu.cibertec.proyecto.service.BannerService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class BannerController {

    private final BannerService bannerService;

    /**
     * GET /api/banners/activos
     * Obtener banners activos para mostrar en el home
     */
    @GetMapping("/activos")
    public ResponseEntity<List<BannerDTO>> obtenerBannersActivos() {
        List<BannerDTO> banners = bannerService.obtenerBannersActivos();
        return ResponseEntity.ok(banners);
    }

    /**
     * GET /api/banners
     * Obtener todos los banners (admin)
     */
    @GetMapping
    public ResponseEntity<List<BannerDTO>> obtenerTodosBanners() {
        List<BannerDTO> banners = bannerService.obtenerTodos();
        return ResponseEntity.ok(banners);
    }

    /**
     * GET /api/banners/{id}
     * Obtener banner por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<BannerDTO> obtenerBannerPorId(@PathVariable Integer id) {
        BannerDTO banner = bannerService.obtenerPorId(id);
        return ResponseEntity.ok(banner);
    }

    /**
     * POST /api/banners
     * Crear nuevo banner
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearBanner(@Valid @RequestBody BannerDTO bannerDTO) {
        try {
            BannerDTO nuevoBanner = bannerService.crear(bannerDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Banner creado exitosamente");
            response.put("data", nuevoBanner);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PUT /api/banners/{id}
     * Actualizar banner existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarBanner(
            @PathVariable Integer id,
            @Valid @RequestBody BannerDTO bannerDTO) {
        try {
            BannerDTO bannerActualizado = bannerService.actualizar(id, bannerDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Banner actualizado exitosamente");
            response.put("data", bannerActualizado);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/banners/{id}
     * Eliminar (desactivar) banner
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarBanner(@PathVariable Integer id) {
        try {
            bannerService.eliminar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Banner eliminado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}