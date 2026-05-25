package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetodoPagoDTO {

    private Integer idMetodoPago;
    private String nombreMetodo;
    private String descripcion;
    private String iconoUrl;
    private Boolean estado;
    private LocalDateTime fechaCreacion;
}