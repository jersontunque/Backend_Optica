package pe.edu.cibertec.proyecto.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {

    private Integer idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombreProducto;

    private String descripcion;

    @NotNull(message = "La categoría es obligatoria")
    private Integer idCategoria;
    private String nombreCategoria;

    @NotNull(message = "La marca es obligatoria")
    private Integer idMarca;
    private String nombreMarca;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal precioUnitario;

    private BigDecimal precioDescuento;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private String color;
    private String forma;
    private String material;
    private String genero;

    private Boolean esDestacado;
    private Boolean esNuevo;
    private Boolean enPromocion;
    private Boolean estado;

    private String imagenPrincipal;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public BigDecimal getPrecioFinal() {
        return (precioDescuento != null && precioDescuento.compareTo(BigDecimal.ZERO) > 0)
                ? precioDescuento
                : precioUnitario;
    }

    public Integer getPorcentajeDescuento() {
        if (precioDescuento != null && precioDescuento.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal descuento = precioUnitario.subtract(precioDescuento);
            BigDecimal porcentaje = descuento.divide(precioUnitario, 2, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
            return porcentaje.intValue();
        }
        return 0;
    }
}