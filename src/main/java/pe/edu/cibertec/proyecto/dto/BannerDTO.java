package pe.edu.cibertec.proyecto.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerDTO {

    private Integer idBanner;

    @NotBlank(message = "El título del banner es obligatorio")
    private String titulo;

    private String descripcion;

    @NotBlank(message = "La imagen del banner es obligatoria")
    private String imagenUrl;

    private String enlace;

    private Integer orden;

    private Boolean estado;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    private LocalDateTime fechaCreacion;

    public boolean isActivo() {
        if (!estado) return false;

        LocalDate hoy = LocalDate.now();
        boolean despuesDeFechaInicio = (fechaInicio == null || !hoy.isBefore(fechaInicio));
        boolean antesDeFechaFin = (fechaFin == null || !hoy.isAfter(fechaFin));

        return despuesDeFechaInicio && antesDeFechaFin;
    }
}