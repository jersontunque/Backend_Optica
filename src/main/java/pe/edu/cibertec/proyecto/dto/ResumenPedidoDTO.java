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
public class ResumenPedidoDTO {
    private Integer idPedido;
    private String numeroPedido;
    private String estadoPedido;
    private String estadoPago;
    private BigDecimal subtotal;
    private BigDecimal costoEnvio;
    private BigDecimal descuento;
    private BigDecimal total;
    private LocalDateTime fechaPedido;

    private List<DetallePedidoDTO> productos;

    private String tipoEntrega;
    private DireccionEnvioDTO direccionEnvio;
    private String sucursalRecojo;

    private MetodoPagoDTO metodoPago;
}