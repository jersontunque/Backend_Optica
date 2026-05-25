package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.ProductoDTO;
import pe.edu.cibertec.proyecto.dto.ProductoDetalleDTO;
import pe.edu.cibertec.proyecto.service.ProductoService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ProductoController {

    private final ProductoService productoService;

    /**
     * GET /api/productos
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodosProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "fechaCreacion") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Map<String, Object> response = productoService.obtenerTodos(page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/buscar
     */
    @GetMapping("/buscar")
    public ResponseEntity<Map<String, Object>> buscarProductos(
            @RequestParam String nombre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.buscarPorNombre(nombre, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/filtrar/categoria/{idCategoria}
     */
    @GetMapping("/filtrar/categoria/{idCategoria}")
    public ResponseEntity<Map<String, Object>> filtrarPorCategoria(
            @PathVariable Integer idCategoria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.filtrarPorCategoria(idCategoria, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/filtrar/marca/{idMarca}
     */
    @GetMapping("/filtrar/marca/{idMarca}")
    public ResponseEntity<Map<String, Object>> filtrarPorMarca(
            @PathVariable Integer idMarca,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.filtrarPorMarca(idMarca, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/filtrar/precio
     */
    @GetMapping("/filtrar/precio")
    public ResponseEntity<Map<String, Object>> filtrarPorPrecio(
            @RequestParam BigDecimal precioMin,
            @RequestParam BigDecimal precioMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.filtrarPorPrecio(precioMin, precioMax, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/busqueda-avanzada
     * Parámetros: nombre, idCategoria, idMarca, precioMin, precioMax, color, forma, genero
     */
    @GetMapping("/busqueda-avanzada")
    public ResponseEntity<Map<String, Object>> busquedaAvanzada(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) Integer idMarca,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String forma,
            @RequestParam(required = false) String genero,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "fechaCreacion") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Map<String, Object> response = productoService.busquedaAvanzada(
                nombre, idCategoria, idMarca, precioMin, precioMax,
                color, forma, genero, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/destacados
     */
    @GetMapping("/destacados")
    public ResponseEntity<List<ProductoDTO>> obtenerProductosDestacados() {
        List<ProductoDTO> productos = productoService.obtenerDestacados();
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/productos/nuevos
     */
    @GetMapping("/nuevos")
    public ResponseEntity<Map<String, Object>> obtenerProductosNuevos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.obtenerNuevos(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/promociones
     */
    @GetMapping("/promociones")
    public ResponseEntity<Map<String, Object>> obtenerProductosEnPromocion(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Map<String, Object> response = productoService.obtenerEnPromocion(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/productos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDetalleDTO> obtenerProductoPorId(@PathVariable Integer id) {
        ProductoDetalleDTO producto = productoService.obtenerDetallePorId(id);
        return ResponseEntity.ok(producto);
    }

    /**
     * GET /api/productos/{id}/relacionados
     */
    @GetMapping("/{id}/relacionados")
    public ResponseEntity<List<ProductoDTO>> obtenerProductosRelacionados(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "4") int limit) {

        List<ProductoDTO> productos = productoService.obtenerRelacionados(id, limit);
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/productos/filtros/disponibles
     */
    @GetMapping("/filtros/disponibles")
    public ResponseEntity<Map<String, List<String>>> obtenerFiltrosDisponibles() {
        Map<String, List<String>> filtros = productoService.obtenerFiltrosDisponibles();
        return ResponseEntity.ok(filtros);
    }

    /**
     * POST /api/productos
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearProducto(@Valid @RequestBody ProductoDTO productoDTO) {
        try {
            ProductoDTO nuevoProducto = productoService.crear(productoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto creado exitosamente");
            response.put("data", nuevoProducto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * PUT /api/productos/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarProducto(
            @PathVariable Integer id,
            @Valid @RequestBody ProductoDTO productoDTO) {
        try {
            ProductoDTO productoActualizado = productoService.actualizar(id, productoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto actualizado exitosamente");
            response.put("data", productoActualizado);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * DELETE /api/productos/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarProducto(@PathVariable Integer id) {
        try {
            productoService.eliminar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto eliminado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}