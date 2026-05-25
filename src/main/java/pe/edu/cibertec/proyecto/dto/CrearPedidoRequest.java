package pe.edu.cibertec.proyecto.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrearPedidoRequest {

    @NotNull(message = "El ID del usuario es obligatorio")
    private Integer idUsuario;

    @NotNull(message = "El tipo de entrega es obligatorio")
    private String tipoEntrega;

    private Integer idDireccionEnvio;

    private Integer idSucursalRecojo;

    @NotNull(message = "El método de pago es obligatorio")
    private Integer idMetodoPago;

    private String notas;
}