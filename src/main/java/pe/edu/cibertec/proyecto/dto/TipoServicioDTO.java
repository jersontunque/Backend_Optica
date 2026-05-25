package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoServicioDTO {
    private Integer idTipoServicio;
    private String nombreServicio;
    private String descripcion;
    private Integer duracionMinutos;
    private BigDecimal precio;
    private Boolean estado;
    private LocalDateTime fechaCreacion;
}