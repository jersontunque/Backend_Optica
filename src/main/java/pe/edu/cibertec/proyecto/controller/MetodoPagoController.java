package pe.edu.cibertec.proyecto.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.MetodoPagoDTO;
import pe.edu.cibertec.proyecto.service.MetodoPagoService;

import java.util.List;

@RestController
@RequestMapping("/api/metodos-pago")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class MetodoPagoController {

    private final MetodoPagoService metodoPagoService;

    /**
     * GET /api/metodos-pago
     */
    @GetMapping
    public ResponseEntity<List<MetodoPagoDTO>> obtenerMetodosPago() {
        List<MetodoPagoDTO> metodos = metodoPagoService.obtenerActivos();
        return ResponseEntity.ok(metodos);
    }

    /**
     * GET /api/metodos-pago/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<MetodoPagoDTO> obtenerPorId(@PathVariable Integer id) {
        MetodoPagoDTO metodo = metodoPagoService.obtenerPorId(id);
        return ResponseEntity.ok(metodo);
    }
}