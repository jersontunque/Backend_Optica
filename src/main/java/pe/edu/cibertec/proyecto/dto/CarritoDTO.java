package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarritoDTO {

    private Integer idCarrito;
    private Integer idUsuario;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private List<DetalleCarritoDTO> detalles;

    // Campos calculados
    private Integer totalItems;
    private BigDecimal totalGeneral;

    /**
     * Calcular total de items y total general
     */
    public void calcularTotales() {
        if (detalles != null && !detalles.isEmpty()) {
            this.totalItems = detalles.stream()
                    .mapToInt(DetalleCarritoDTO::getCantidad)
                    .sum();

            this.totalGeneral = detalles.stream()
                    .map(DetalleCarritoDTO::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            this.totalItems = 0;
            this.totalGeneral = BigDecimal.ZERO;
        }
    }
}