package pe.edu.cibertec.proyecto.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.SucursalDTO;
import pe.edu.cibertec.proyecto.service.SucursalService;
import java.util.List;

@RestController
@RequestMapping("/api/sucursales")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SucursalController {

    private final SucursalService sucursalService;

    @GetMapping
    public ResponseEntity<List<SucursalDTO>> obtenerSucursales() {
        List<SucursalDTO> sucursales = sucursalService.obtenerActivas();
        return ResponseEntity.ok(sucursales);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SucursalDTO> obtenerPorId(@PathVariable Integer id) {
        SucursalDTO sucursal = sucursalService.obtenerPorId(id);
        return ResponseEntity.ok(sucursal);
    }

    @GetMapping("/distrito/{distrito}")
    public ResponseEntity<List<SucursalDTO>> buscarPorDistrito(@PathVariable String distrito) {
        List<SucursalDTO> sucursales = sucursalService.buscarPorDistrito(distrito);
        return ResponseEntity.ok(sucursales);
    }
}