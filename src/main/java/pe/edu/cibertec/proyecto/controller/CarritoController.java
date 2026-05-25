package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.AgregarAlCarritoRequest;
import pe.edu.cibertec.proyecto.dto.CarritoDTO;
import pe.edu.cibertec.proyecto.service.CarritoService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CarritoController {

    private final CarritoService carritoService;

    /**
     * GET /api/carrito/{idUsuario}
     * Obtener el carrito activo del usuario
     */
    @GetMapping("/{idUsuario}")
    public ResponseEntity<CarritoDTO> obtenerCarrito(@PathVariable Integer idUsuario) {
        CarritoDTO carrito = carritoService.obtenerCarritoActivo(idUsuario);
        return ResponseEntity.ok(carrito);
    }

    /**
     * POST /api/carrito/agregar
     * Agregar un producto al carrito
     */
    @PostMapping("/agregar")
    public ResponseEntity<Map<String, Object>> agregarProducto(@Valid @RequestBody AgregarAlCarritoRequest request) {
        try {
            CarritoDTO carrito = carritoService.agregarProducto(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto agregado al carrito exitosamente");
            response.put("data", carrito);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PUT /api/carrito/actualizar/{idDetalle}
     * Actualizar la cantidad de un producto en el carrito
     */
    @PutMapping("/actualizar/{idDetalle}")
    public ResponseEntity<Map<String, Object>> actualizarCantidad(
            @PathVariable Integer idDetalle,
            @RequestParam Integer idUsuario,
            @RequestParam Integer cantidad) {
        try {
            CarritoDTO carrito = carritoService.actualizarCantidad(idUsuario, idDetalle, cantidad);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cantidad actualizada exitosamente");
            response.put("data", carrito);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/carrito/eliminar/{idDetalle}
     * Eliminar un producto del carrito
     */
    @DeleteMapping("/eliminar/{idDetalle}")
    public ResponseEntity<Map<String, Object>> eliminarProducto(
            @PathVariable Integer idDetalle,
            @RequestParam Integer idUsuario) {
        try {
            CarritoDTO carrito = carritoService.eliminarProducto(idUsuario, idDetalle);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto eliminado del carrito");
            response.put("data", carrito);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/carrito/vaciar/{idUsuario}
     * Vaciar el carrito completo
     */
    @DeleteMapping("/vaciar/{idUsuario}")
    public ResponseEntity<Map<String, Object>> vaciarCarrito(@PathVariable Integer idUsuario) {
        try {
            carritoService.vaciarCarrito(idUsuario);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Carrito vaciado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * POST /api/carrito/completar/{idUsuario}
     * Completar el carrito (cambiar estado)
     */
    @PostMapping("/completar/{idUsuario}")
    public ResponseEntity<Map<String, Object>> completarCarrito(@PathVariable Integer idUsuario) {
        try {
            carritoService.completarCarrito(idUsuario);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Carrito completado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}