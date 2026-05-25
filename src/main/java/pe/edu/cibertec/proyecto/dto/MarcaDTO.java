package pe.edu.cibertec.proyecto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarcaDTO {

    private Integer idMarca;

    @NotBlank(message = "El nombre de la marca es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombreMarca;

    private String descripcion;

    private String logoUrl;

    private Boolean estado;

    private LocalDateTime fechaCreacion;

    private Integer cantidadProductos;
}