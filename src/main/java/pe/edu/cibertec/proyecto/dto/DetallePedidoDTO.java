package pe.edu.cibertec.proyecto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetallePedidoDTO {
    private Integer idDetallePedido;
    private Integer idPedido;
    private Integer idProducto;
    private String nombreProducto;
    private String imagenPrincipal;
    private String nombreMarca;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
}