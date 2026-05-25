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
public class ProductoDetalleDTO {

    private Integer idProducto;
    private String nombreProducto;
    private String descripcion;

    private Integer idCategoria;
    private String nombreCategoria;

    private Integer idMarca;
    private String nombreMarca;

    private BigDecimal precioUnitario;
    private BigDecimal precioDescuento;
    private Integer stock;

    private String color;
    private String forma;
    private String material;
    private String genero;

    private Boolean esDestacado;
    private Boolean esNuevo;
    private Boolean enPromocion;
    private Boolean estado;

    private List<ImagenProductoDTO> imagenes;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImagenProductoDTO {
        private Integer idImagen;
        private String urlImagen;
        private Boolean esPrincipal;
        private Integer orden;
    }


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