package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.AgregarAlCarritoRequest;
import pe.edu.cibertec.proyecto.dto.CarritoDTO;
import pe.edu.cibertec.proyecto.dto.DetalleCarritoDTO;
import pe.edu.cibertec.proyecto.model.Carrito;
import pe.edu.cibertec.proyecto.model.DetalleCarrito;
import pe.edu.cibertec.proyecto.model.Producto;
import pe.edu.cibertec.proyecto.repository.CarritoRepository;
import pe.edu.cibertec.proyecto.repository.DetalleCarritoRepository;
import pe.edu.cibertec.proyecto.repository.ImagenProductoRepository;
import pe.edu.cibertec.proyecto.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final DetalleCarritoRepository detalleCarritoRepository;
    private final ProductoRepository productoRepository;
    private final ImagenProductoRepository imagenProductoRepository;

    /**
     * Obtener o crear el carrito activo del usuario
     */
    @Transactional
    public CarritoDTO obtenerCarritoActivo(Integer idUsuario) {
        log.info("Obteniendo carrito activo para usuario: {}", idUsuario);

        Carrito carrito = carritoRepository.findCarritoActivoByUsuario(idUsuario)
                .orElseGet(() -> {
                    log.info("Creando nuevo carrito para usuario: {}", idUsuario);
                    Carrito nuevoCarrito = new Carrito();
                    nuevoCarrito.setIdUsuario(idUsuario);
                    nuevoCarrito.setEstado(Carrito.EstadoCarrito.ACTIVO);
                    return carritoRepository.save(nuevoCarrito);
                });

        return convertirADTO(carrito);
    }

    /**
     * Agregar producto al carrito
     */
    @Transactional
    public CarritoDTO agregarProducto(AgregarAlCarritoRequest request) {
        log.info("Agregando producto {} al carrito del usuario {}", request.getIdProducto(), request.getIdUsuario());

        // Validar que el producto existe
        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + request.getIdProducto()));

        // Validar stock disponible
        if (producto.getStock() < request.getCantidad()) {
            throw new RuntimeException("Stock insuficiente. Disponible: " + producto.getStock());
        }

        // Obtener o crear carrito activo
        Carrito carrito = carritoRepository.findCarritoActivoByUsuario(request.getIdUsuario())
                .orElseGet(() -> {
                    Carrito nuevoCarrito = new Carrito();
                    nuevoCarrito.setIdUsuario(request.getIdUsuario());
                    nuevoCarrito.setEstado(Carrito.EstadoCarrito.ACTIVO);
                    return carritoRepository.save(nuevoCarrito);
                });

        // Verificar si el producto ya está en el carrito
        DetalleCarrito detalle = detalleCarritoRepository
                .findByCarritoAndProducto(carrito.getIdCarrito(), request.getIdProducto())
                .orElse(null);

        if (detalle != null) {
            // Actualizar cantidad si ya existe
            int nuevaCantidad = detalle.getCantidad() + request.getCantidad();

            if (producto.getStock() < nuevaCantidad) {
                throw new RuntimeException("Stock insuficiente para la cantidad solicitada. Disponible: " + producto.getStock());
            }

            detalle.setCantidad(nuevaCantidad);
            detalle.calcularSubtotal();
            detalleCarritoRepository.save(detalle);
            log.info("Cantidad actualizada para producto {} en carrito", request.getIdProducto());
        } else {
            // Crear nuevo detalle
            detalle = new DetalleCarrito();
            detalle.setCarrito(carrito);
            detalle.setProducto(producto);
            detalle.setCantidad(request.getCantidad());

            // Usar precio con descuento si existe, sino el precio normal
            BigDecimal precio = (producto.getPrecioDescuento() != null && producto.getPrecioDescuento().compareTo(BigDecimal.ZERO) > 0)
                    ? producto.getPrecioDescuento()
                    : producto.getPrecioUnitario();

            detalle.setPrecioUnitario(precio);
            detalle.calcularSubtotal();
            detalleCarritoRepository.save(detalle);
            log.info("Producto {} agregado al carrito", request.getIdProducto());
        }

        return convertirADTO(carrito);
    }

    /**
     * Actualizar cantidad de un producto en el carrito
     */
    @Transactional
    public CarritoDTO actualizarCantidad(Integer idUsuario, Integer idDetalle, Integer nuevaCantidad) {
        log.info("Actualizando cantidad del detalle {} a {}", idDetalle, nuevaCantidad);

        if (nuevaCantidad < 1) {
            throw new RuntimeException("La cantidad debe ser al menos 1");
        }

        DetalleCarrito detalle = detalleCarritoRepository.findById(idDetalle)
                .orElseThrow(() -> new RuntimeException("Detalle de carrito no encontrado"));

        // Verificar que el detalle pertenece al usuario
        if (!detalle.getCarrito().getIdUsuario().equals(idUsuario)) {
            throw new RuntimeException("No tienes permiso para modificar este carrito");
        }

        // Validar stock
        if (detalle.getProducto().getStock() < nuevaCantidad) {
            throw new RuntimeException("Stock insuficiente. Disponible: " + detalle.getProducto().getStock());
        }

        detalle.setCantidad(nuevaCantidad);
        detalle.calcularSubtotal();
        detalleCarritoRepository.save(detalle);

        return convertirADTO(detalle.getCarrito());
    }

    /**
     * Eliminar un producto del carrito
     */
    @Transactional
    public CarritoDTO eliminarProducto(Integer idUsuario, Integer idDetalle) {
        log.info("Eliminando producto del carrito - Detalle: {}", idDetalle);

        DetalleCarrito detalle = detalleCarritoRepository.findById(idDetalle)
                .orElseThrow(() -> new RuntimeException("Detalle de carrito no encontrado"));

        // Verificar que el detalle pertenece al usuario
        if (!detalle.getCarrito().getIdUsuario().equals(idUsuario)) {
            throw new RuntimeException("No tienes permiso para modificar este carrito");
        }

        Carrito carrito = detalle.getCarrito();
        detalleCarritoRepository.delete(detalle);
        log.info("Producto eliminado del carrito exitosamente");

        return convertirADTO(carrito);
    }

    /**
     * Vaciar el carrito completo
     */
    @Transactional
    public void vaciarCarrito(Integer idUsuario) {
        log.info("Vaciando carrito del usuario: {}", idUsuario);

        Carrito carrito = carritoRepository.findCarritoActivoByUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));

        detalleCarritoRepository.deleteByCarritoIdCarrito(carrito.getIdCarrito());
        log.info("Carrito vaciado exitosamente");
    }

    /**
     * Completar el carrito (cambiar estado a Completado)
     */
    @Transactional
    public void completarCarrito(Integer idUsuario) {
        log.info("Completando carrito del usuario: {}", idUsuario);

        Carrito carrito = carritoRepository.findCarritoActivoByUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));

        carrito.setEstado(Carrito.EstadoCarrito.COMPLETADO);
        carritoRepository.save(carrito);
        log.info("Carrito completado exitosamente");
    }

    /**
     * Convertir entidad Carrito a DTO
     */
    private CarritoDTO convertirADTO(Carrito carrito) {
        CarritoDTO dto = new CarritoDTO();
        dto.setIdCarrito(carrito.getIdCarrito());
        dto.setIdUsuario(carrito.getIdUsuario());
        dto.setEstado(carrito.getEstado().name());
        dto.setFechaCreacion(carrito.getFechaCreacion());
        dto.setFechaActualizacion(carrito.getFechaActualizacion());

        // Obtener detalles del carrito
        List<DetalleCarrito> detalles = detalleCarritoRepository.findByCarritoId(carrito.getIdCarrito());
        List<DetalleCarritoDTO> detallesDTO = detalles.stream()
                .map(this::convertirDetalleADTO)
                .collect(Collectors.toList());

        dto.setDetalles(detallesDTO);
        dto.calcularTotales();

        return dto;
    }

    /**
     * Convertir entidad DetalleCarrito a DTO
     */
    private DetalleCarritoDTO convertirDetalleADTO(DetalleCarrito detalle) {
        DetalleCarritoDTO dto = new DetalleCarritoDTO();
        dto.setIdDetalle(detalle.getIdDetalle());
        dto.setIdCarrito(detalle.getCarrito().getIdCarrito());
        dto.setIdProducto(detalle.getProducto().getIdProducto());
        dto.setNombreProducto(detalle.getProducto().getNombreProducto());
        dto.setNombreMarca(detalle.getProducto().getMarca().getNombreMarca());
        dto.setNombreCategoria(detalle.getProducto().getCategoria().getNombreCategoria());
        dto.setCantidad(detalle.getCantidad());
        dto.setPrecioUnitario(detalle.getPrecioUnitario());
        dto.setSubtotal(detalle.getSubtotal());
        dto.setFechaAgregado(detalle.getFechaAgregado());
        dto.setStockDisponible(detalle.getProducto().getStock());

        // Obtener imagen principal
        imagenProductoRepository.findImagenPrincipal(detalle.getProducto().getIdProducto())
                .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));

        return dto;
    }
}