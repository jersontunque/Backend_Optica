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
public class PedidoDTO {
    private Integer idPedido;
    private String numeroPedido;
    private Integer idUsuario;
    private String tipoEntrega;
    private String estadoPedido;
    private String estadoPago;
    private BigDecimal subtotal;
    private BigDecimal costoEnvio;
    private BigDecimal descuento;
    private BigDecimal total;
    private String notas;
    private LocalDateTime fechaPedido;
    private LocalDateTime fechaActualizacion;


    private DireccionEnvioDTO direccionEnvio;
    private MetodoPagoDTO metodoPago;
    private Integer cantidadProductos;
}