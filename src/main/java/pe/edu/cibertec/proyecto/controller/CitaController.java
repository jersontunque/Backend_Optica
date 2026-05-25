package pe.edu.cibertec.proyecto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.proyecto.dto.CitaDTO;
import pe.edu.cibertec.proyecto.dto.CrearCitaRequest;
import pe.edu.cibertec.proyecto.service.CitaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CitaController {

    private final CitaService citaService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearCita(@Valid @RequestBody CrearCitaRequest request) {
        try {
            CitaDTO cita = citaService.crearCita(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cita agendada exitosamente");
            response.put("data", cita);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<CitaDTO>> obtenerCitasUsuario(@PathVariable Integer idUsuario) {
        List<CitaDTO> citas = citaService.obtenerCitasUsuario(idUsuario);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/usuario/{idUsuario}/programadas")
    public ResponseEntity<List<CitaDTO>> obtenerCitasProgramadas(@PathVariable Integer idUsuario) {
        List<CitaDTO> citas = citaService.obtenerCitasProgramadas(idUsuario);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/numero/{numeroCita}")
    public ResponseEntity<CitaDTO> obtenerPorNumero(@PathVariable String numeroCita) {
        try {
            CitaDTO cita = citaService.obtenerPorNumero(numeroCita);
            return ResponseEntity.ok(cita);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/horarios-disponibles")
    public ResponseEntity<List<LocalTime>> obtenerHorariosDisponibles(
            @RequestParam Integer idSucursal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<LocalTime> horarios = citaService.obtenerHorariosDisponibles(idSucursal, fecha);
        return ResponseEntity.ok(horarios);
    }

    @PatchMapping("/{idCita}/cancelar")
    public ResponseEntity<Map<String, Object>> cancelarCita(
            @PathVariable Integer idCita,
            @RequestParam Integer idUsuario) {
        try {
            citaService.cancelarCita(idCita, idUsuario);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cita cancelada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}