package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SucursalDTO {
    private Integer idSucursal;
    private String nombreSucursal;
    private String direccion;
    private String departamento;
    private String provincia;
    private String distrito;
    private String telefono;
    private String email;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String horarioAtencion;
    private Boolean estado;
    private LocalDateTime fechaCreacion;
}