package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetalleCarritoDTO {

    private Integer idDetalle;
    private Integer idCarrito;

    private Integer idProducto;
    private String nombreProducto;
    private String imagenPrincipal;
    private String nombreMarca;
    private String nombreCategoria;

    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private LocalDateTime fechaAgregado;

    private Integer stockDisponible;
}