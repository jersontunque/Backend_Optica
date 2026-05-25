package pe.edu.cibertec.proyecto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DireccionEnvioDTO {

    private Integer idDireccion;

    @NotNull(message = "El ID del usuario es obligatorio")
    private Integer idUsuario;

    @NotBlank(message = "El nombre del destinatario es obligatorio")
    @Size(max = 150)
    private String nombreDestinatario;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20)
    private String telefonoDestinatario;

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 100)
    private String departamento;

    @NotBlank(message = "La provincia es obligatoria")
    @Size(max = 100)
    private String provincia;

    @NotBlank(message = "El distrito es obligatorio")
    @Size(max = 100)
    private String distrito;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 255)
    private String direccionLinea1;

    @Size(max = 255)
    private String direccionLinea2;

    private String referencia;

    @Size(max = 10)
    private String codigoPostal;

    private Boolean esPrincipal;
    private Boolean estado;
    private LocalDateTime fechaCreacion;
}