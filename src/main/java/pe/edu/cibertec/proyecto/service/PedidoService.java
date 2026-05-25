package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.*;
import pe.edu.cibertec.proyecto.model.*;
import pe.edu.cibertec.proyecto.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final CarritoRepository carritoRepository;
    private final DetalleCarritoRepository detalleCarritoRepository;
    private final DireccionEnvioRepository direccionEnvioRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final ProductoRepository productoRepository;
    private final ImagenProductoRepository imagenProductoRepository;

    /**
     * Crear pedido desde el carrito del usuario
     */
    @Transactional
    public ResumenPedidoDTO crearPedido(CrearPedidoRequest request) {
        log.info("Creando pedido para usuario: {}", request.getIdUsuario());

        // 1. Validar que el carrito existe y tiene productos
        Carrito carrito = carritoRepository.findCarritoActivoByUsuario(request.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("No tienes un carrito activo"));

        List<DetalleCarrito> detallesCarrito = detalleCarritoRepository.findByCarritoId(carrito.getIdCarrito());
        if (detallesCarrito.isEmpty()) {
            throw new RuntimeException("Tu carrito está vacío");
        }

        // 2. Validar stock de todos los productos
        for (DetalleCarrito detalle : detallesCarrito) {
            Producto producto = detalle.getProducto();
            if (producto.getStock() < detalle.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombreProducto() +
                        ". Disponible: " + producto.getStock());
            }
        }

        // 3. Validar dirección de envío o sucursal según el tipo de entrega
        DireccionEnvio direccionEnvio = null;
        if ("ENVIO".equalsIgnoreCase(request.getTipoEntrega())) {
            if (request.getIdDireccionEnvio() == null) {
                throw new RuntimeException("Debe seleccionar una dirección de envío");
            }
            direccionEnvio = direccionEnvioRepository.findById(request.getIdDireccionEnvio())
                    .orElseThrow(() -> new RuntimeException("Dirección de envío no encontrada"));

            // Verificar que la dirección pertenece al usuario
            if (!direccionEnvio.getIdUsuario().equals(request.getIdUsuario())) {
                throw new RuntimeException("La dirección no pertenece al usuario");
            }
        } else if ("RECOJO_EN_TIENDA".equalsIgnoreCase(request.getTipoEntrega())) {
            if (request.getIdSucursalRecojo() == null) {
                throw new RuntimeException("Debe seleccionar una sucursal para el recojo");
            }
        } else {
            throw new RuntimeException("Tipo de entrega inválido");
        }

        // 4. Validar método de pago
        MetodoPago metodoPago = metodoPagoRepository.findById(request.getIdMetodoPago())
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));

        // 5. Calcular totales
        BigDecimal subtotal = detallesCarrito.stream()
                .map(DetalleCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal costoEnvio = "ENVIO".equalsIgnoreCase(request.getTipoEntrega())
                ? new BigDecimal("10.00") // Costo fijo de envío
                : BigDecimal.ZERO;

        BigDecimal descuento = BigDecimal.ZERO; // Puedes implementar lógica de descuentos aquí
        BigDecimal total = subtotal.add(costoEnvio).subtract(descuento);

        // 6. Crear el pedido
        Pedido pedido = new Pedido();
        pedido.setNumeroPedido(generarNumeroPedido());
        pedido.setIdUsuario(request.getIdUsuario());
        pedido.setDireccionEnvio(direccionEnvio);
        pedido.setTipoEntrega(Pedido.TipoEntrega.valueOf(request.getTipoEntrega().toUpperCase()));
        pedido.setIdSucursalRecojo(request.getIdSucursalRecojo());
        pedido.setMetodoPago(metodoPago);
        pedido.setSubtotal(subtotal);
        pedido.setCostoEnvio(costoEnvio);
        pedido.setDescuento(descuento);
        pedido.setTotal(total);
        pedido.setEstadoPedido(Pedido.EstadoPedido.PENDIENTE);
        pedido.setEstadoPago(Pedido.EstadoPago.PENDIENTE);
        pedido.setNotas(request.getNotas());

        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        log.info("Pedido creado con número: {}", pedidoGuardado.getNumeroPedido());

        // 7. Crear detalles del pedido desde el carrito
        for (DetalleCarrito detalleCarrito : detallesCarrito) {
            DetallePedido detallePedido = new DetallePedido();
            detallePedido.setPedido(pedidoGuardado);
            detallePedido.setProducto(detalleCarrito.getProducto());
            detallePedido.setCantidad(detalleCarrito.getCantidad());
            detallePedido.setPrecioUnitario(detalleCarrito.getPrecioUnitario());
            detallePedido.calcularSubtotal();
            detallePedidoRepository.save(detallePedido);

            // 8. Reducir stock del producto
            Producto producto = detalleCarrito.getProducto();
            producto.setStock(producto.getStock() - detalleCarrito.getCantidad());
            productoRepository.save(producto);
        }

        // 9. Completar el carrito (cambiar estado)
        carrito.setEstado(Carrito.EstadoCarrito.COMPLETADO);
        carritoRepository.save(carrito);

        log.info("Pedido completado exitosamente");

        // 10. Simular procesamiento de pago (aquí se integraría con pasarela real)
        boolean pagoExitoso = simularProcesoPago(metodoPago.getNombreMetodo());
        if (pagoExitoso) {
            pedidoGuardado.setEstadoPago(Pedido.EstadoPago.PAGADO);
            pedidoGuardado.setEstadoPedido(Pedido.EstadoPedido.CONFIRMADO);
            pedidoRepository.save(pedidoGuardado);
            log.info("Pago procesado exitosamente");
        } else {
            pedidoGuardado.setEstadoPago(Pedido.EstadoPago.FALLIDO);
            pedidoRepository.save(pedidoGuardado);
            throw new RuntimeException("El pago ha fallado. Por favor, intenta nuevamente.");
        }

        return obtenerResumenPedido(pedidoGuardado.getIdPedido());
    }

    /**
     * Obtener resumen completo del pedido
     */
    @Transactional(readOnly = true)
    public ResumenPedidoDTO obtenerResumenPedido(Integer idPedido) {
        log.info("Obteniendo resumen del pedido: {}", idPedido);

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        ResumenPedidoDTO resumen = new ResumenPedidoDTO();
        resumen.setIdPedido(pedido.getIdPedido());
        resumen.setNumeroPedido(pedido.getNumeroPedido());
        resumen.setEstadoPedido(pedido.getEstadoPedido().name());
        resumen.setEstadoPago(pedido.getEstadoPago().name());
        resumen.setSubtotal(pedido.getSubtotal());
        resumen.setCostoEnvio(pedido.getCostoEnvio());
        resumen.setDescuento(pedido.getDescuento());
        resumen.setTotal(pedido.getTotal());
        resumen.setFechaPedido(pedido.getFechaPedido());
        resumen.setTipoEntrega(pedido.getTipoEntrega().name());

        // Dirección de envío
        if (pedido.getDireccionEnvio() != null) {
            DireccionEnvioDTO direccionDTO = new DireccionEnvioDTO();
            direccionDTO.setNombreDestinatario(pedido.getDireccionEnvio().getNombreDestinatario());
            direccionDTO.setTelefonoDestinatario(pedido.getDireccionEnvio().getTelefonoDestinatario());
            direccionDTO.setDepartamento(pedido.getDireccionEnvio().getDepartamento());
            direccionDTO.setProvincia(pedido.getDireccionEnvio().getProvincia());
            direccionDTO.setDistrito(pedido.getDireccionEnvio().getDistrito());
            direccionDTO.setDireccionLinea1(pedido.getDireccionEnvio().getDireccionLinea1());
            direccionDTO.setDireccionLinea2(pedido.getDireccionEnvio().getDireccionLinea2());
            direccionDTO.setReferencia(pedido.getDireccionEnvio().getReferencia());
            resumen.setDireccionEnvio(direccionDTO);
        }

        // Método de pago
        MetodoPagoDTO metodoPagoDTO = new MetodoPagoDTO();
        metodoPagoDTO.setIdMetodoPago(pedido.getMetodoPago().getIdMetodoPago());
        metodoPagoDTO.setNombreMetodo(pedido.getMetodoPago().getNombreMetodo());
        metodoPagoDTO.setDescripcion(pedido.getMetodoPago().getDescripcion());
        resumen.setMetodoPago(metodoPagoDTO);

        // Productos del pedido
        List<DetallePedido> detalles = detallePedidoRepository.findByPedidoId(idPedido);
        List<DetallePedidoDTO> productosDTO = detalles.stream()
                .map(this::convertirDetalleADTO)
                .collect(Collectors.toList());
        resumen.setProductos(productosDTO);

        return resumen;
    }

    /**
     * Obtener pedido por número
     */
    @Transactional(readOnly = true)
    public ResumenPedidoDTO obtenerPorNumeroPedido(String numeroPedido) {
        log.info("Buscando pedido con número: {}", numeroPedido);
        Pedido pedido = pedidoRepository.findByNumeroPedido(numeroPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con número: " + numeroPedido));
        return obtenerResumenPedido(pedido.getIdPedido());
    }

    /**
     * Obtener todos los pedidos de un usuario
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerPedidosUsuario(Integer idUsuario, int page, int size) {
        log.info("Obteniendo pedidos del usuario: {}", idUsuario);

        Pageable pageable = PageRequest.of(page, size);
        Page<Pedido> pagePedidos = pedidoRepository.findByUsuario(idUsuario, pageable);

        List<PedidoDTO> pedidosDTO = pagePedidos.getContent().stream()
                .map(this::convertirPedidoADTO)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("pedidos", pedidosDTO);
        response.put("currentPage", pagePedidos.getNumber());
        response.put("totalItems", pagePedidos.getTotalElements());
        response.put("totalPages", pagePedidos.getTotalPages());
        response.put("pageSize", pagePedidos.getSize());

        return response;
    }

    /**
     * Generar número único de pedido
     */
    private String generarNumeroPedido() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        String numeroPedido = "PED-" + timestamp + random;

        // Verificar que no exista
        while (pedidoRepository.existsByNumeroPedido(numeroPedido)) {
            random = String.format("%04d", new Random().nextInt(10000));
            numeroPedido = "PED-" + timestamp + random;
        }

        return numeroPedido;
    }

    /**
     * Simular proceso de pago (90% de éxito)
     */
    private boolean simularProcesoPago(String metodoPago) {
        log.info("Simulando pago con método: {}", metodoPago);

        // Simular tiempo de procesamiento
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 90% de probabilidad de éxito
        return new Random().nextInt(100) < 90;
    }

    /**
     * Convertir Pedido a DTO simple
     */
    private PedidoDTO convertirPedidoADTO(Pedido pedido) {
        PedidoDTO dto = new PedidoDTO();
        dto.setIdPedido(pedido.getIdPedido());
        dto.setNumeroPedido(pedido.getNumeroPedido());
        dto.setIdUsuario(pedido.getIdUsuario());
        dto.setTipoEntrega(pedido.getTipoEntrega().name());
        dto.setEstadoPedido(pedido.getEstadoPedido().name());
        dto.setEstadoPago(pedido.getEstadoPago().name());
        dto.setSubtotal(pedido.getSubtotal());
        dto.setCostoEnvio(pedido.getCostoEnvio());
        dto.setDescuento(pedido.getDescuento());
        dto.setTotal(pedido.getTotal());
        dto.setNotas(pedido.getNotas());
        dto.setFechaPedido(pedido.getFechaPedido());
        dto.setFechaActualizacion(pedido.getFechaActualizacion());

        // Contar cantidad de productos
        List<DetallePedido> detalles = detallePedidoRepository.findByPedidoId(pedido.getIdPedido());
        dto.setCantidadProductos(detalles.stream().mapToInt(DetallePedido::getCantidad).sum());

        return dto;
    }

    /**
     * Convertir DetallePedido a DTO
     */
    private DetallePedidoDTO convertirDetalleADTO(DetallePedido detalle) {
        DetallePedidoDTO dto = new DetallePedidoDTO();
        dto.setIdDetallePedido(detalle.getIdDetallePedido());
        dto.setIdPedido(detalle.getPedido().getIdPedido());
        dto.setIdProducto(detalle.getProducto().getIdProducto());
        dto.setNombreProducto(detalle.getProducto().getNombreProducto());
        dto.setNombreMarca(detalle.getProducto().getMarca().getNombreMarca());
        dto.setCantidad(detalle.getCantidad());
        dto.setPrecioUnitario(detalle.getPrecioUnitario());
        dto.setSubtotal(detalle.getSubtotal());

        // Obtener imagen principal
        imagenProductoRepository.findImagenPrincipal(detalle.getProducto().getIdProducto())
                .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));

        return dto;
    }
}