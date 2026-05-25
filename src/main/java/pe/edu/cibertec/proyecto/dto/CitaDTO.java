package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaDTO {
    private Integer idCita;
    private String numeroCita;
    private Integer idUsuario;
    private SucursalDTO sucursal;
    private TipoServicioDTO tipoServicio;
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private String estadoCita;
    private String notas;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}