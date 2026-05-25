package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.CrearPedidoRequest;
import pe.edu.cibertec.proyecto.dto.ResumenPedidoDTO;
import pe.edu.cibertec.proyecto.service.PedidoService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PedidoController {

    private final PedidoService pedidoService;

    /**
     * POST /api/pedidos
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearPedido(@Valid @RequestBody CrearPedidoRequest request) {
        try {
            ResumenPedidoDTO pedido = pedidoService.crearPedido(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pedido creado exitosamente");
            response.put("data", pedido);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * GET /api/pedidos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResumenPedidoDTO> obtenerPedido(@PathVariable Integer id) {
        try {
            ResumenPedidoDTO pedido = pedidoService.obtenerResumenPedido(id);
            return ResponseEntity.ok(pedido);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/pedidos/numero/{numeroPedido}
     */
    @GetMapping("/numero/{numeroPedido}")
    public ResponseEntity<ResumenPedidoDTO> obtenerPorNumero(@PathVariable String numeroPedido) {
        try {
            ResumenPedidoDTO pedido = pedidoService.obtenerPorNumeroPedido(numeroPedido);
            return ResponseEntity.ok(pedido);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/pedidos/usuario/{idUsuario}
     */
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<Map<String, Object>> obtenerPedidosUsuario(
            @PathVariable Integer idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Map<String, Object> pedidos = pedidoService.obtenerPedidosUsuario(idUsuario, page, size);
        return ResponseEntity.ok(pedidos);
    }
}