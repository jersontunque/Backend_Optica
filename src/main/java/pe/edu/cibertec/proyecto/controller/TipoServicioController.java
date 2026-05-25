package pe.edu.cibertec.proyecto.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.TipoServicioDTO;
import pe.edu.cibertec.proyecto.service.TipoServicioService;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-servicio")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TipoServicioController {

    private final TipoServicioService tipoServicioService;

    @GetMapping
    public ResponseEntity<List<TipoServicioDTO>> obtenerTiposServicio() {
        List<TipoServicioDTO> tipos = tipoServicioService.obtenerActivos();
        return ResponseEntity.ok(tipos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoServicioDTO> obtenerPorId(@PathVariable Integer id) {
        TipoServicioDTO tipo = tipoServicioService.obtenerPorId(id);
        return ResponseEntity.ok(tipo);
    }
}