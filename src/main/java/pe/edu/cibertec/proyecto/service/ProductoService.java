package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.ProductoDTO;
import pe.edu.cibertec.proyecto.dto.ProductoDetalleDTO;
import pe.edu.cibertec.proyecto.model.Categoria;
import pe.edu.cibertec.proyecto.model.ImagenProducto;
import pe.edu.cibertec.proyecto.model.Marca;
import pe.edu.cibertec.proyecto.model.Producto;
import pe.edu.cibertec.proyecto.repository.CategoriaRepository;
import pe.edu.cibertec.proyecto.repository.ImagenProductoRepository;
import pe.edu.cibertec.proyecto.repository.MarcaRepository;
import pe.edu.cibertec.proyecto.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ImagenProductoRepository imagenProductoRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todos los productos con paginación
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerTodos(int page, int size, String sortBy, String sortDir) {
        log.info("Obteniendo productos - Página: {}, Tamaño: {}", page, size);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Producto> pageProductos = productoRepository.findByEstadoTrue(pageable);

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Buscar productos por nombre
     */
    @Transactional(readOnly = true)
    public Map<String, Object> buscarPorNombre(String nombre, int page, int size) {
        log.info("Buscando productos por nombre: {}", nombre);

        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.buscarPorNombre(nombre, pageable);

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Filtrar productos por categoría
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filtrarPorCategoria(Integer idCategoria, int page, int size) {
        log.info("Filtrando productos por categoría ID: {}", idCategoria);

        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.findByCategoria(idCategoria, pageable);

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Filtrar productos por marca
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filtrarPorMarca(Integer idMarca, int page, int size) {
        log.info("Filtrando productos por marca ID: {}", idMarca);

        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.findByMarca(idMarca, pageable);

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Filtrar productos por rango de precio
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filtrarPorPrecio(BigDecimal precioMin, BigDecimal precioMax, int page, int size) {
        log.info("Filtrando productos por precio: {} - {}", precioMin, precioMax);

        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.findByRangoPrecio(precioMin, precioMax, pageable);

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Búsqueda avanzada con múltiples filtros
     */
    @Transactional(readOnly = true)
    public Map<String, Object> busquedaAvanzada(
            String nombre,
            Integer idCategoria,
            Integer idMarca,
            BigDecimal precioMin,
            BigDecimal precioMax,
            String color,
            String forma,
            String genero,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        log.info("Búsqueda avanzada de productos");

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Producto.Genero generoEnum = null;
        if (genero != null && !genero.isEmpty()) {
            try {
                generoEnum = Producto.Genero.valueOf(genero.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Género inválido: {}", genero);
            }
        }

        Page<Producto> pageProductos = productoRepository.busquedaAvanzada(
                nombre, idCategoria, idMarca, precioMin, precioMax,
                color, forma, generoEnum, pageable
        );

        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Obtener productos destacados
     */
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerDestacados() {
        log.info("Obteniendo productos destacados");
        return productoRepository.findProductosDestacados().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener productos nuevos
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerNuevos(int page, int size) {
        log.info("Obteniendo productos nuevos");
        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.findProductosNuevos(pageable);
        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Obtener productos en promoción
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEnPromocion(int page, int size) {
        log.info("Obteniendo productos en promoción");
        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> pageProductos = productoRepository.findProductosEnPromocion(pageable);
        return crearRespuestaPaginada(pageProductos);
    }

    /**
     * Obtener detalle completo de un producto por ID
     */
    @Transactional(readOnly = true)
    public ProductoDetalleDTO obtenerDetallePorId(Integer id) {
        log.info("Obteniendo detalle del producto con ID: {}", id);
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return convertirADetalleDTO(producto);
    }

    /**
     * Crear nuevo producto
     */
    @Transactional
    public ProductoDTO crear(ProductoDTO productoDTO) {
        log.info("Creando nuevo producto: {}", productoDTO.getNombreProducto());

        Categoria categoria = categoriaRepository.findById(productoDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        Marca marca = marcaRepository.findById(productoDTO.getIdMarca())
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        Producto producto = new Producto();
        producto.setNombreProducto(productoDTO.getNombreProducto());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setCategoria(categoria);
        producto.setMarca(marca);
        producto.setPrecioUnitario(productoDTO.getPrecioUnitario());
        producto.setPrecioDescuento(productoDTO.getPrecioDescuento());
        producto.setStock(productoDTO.getStock());
        producto.setColor(productoDTO.getColor());
        producto.setForma(productoDTO.getForma());
        producto.setMaterial(productoDTO.getMaterial());

        if (productoDTO.getGenero() != null) {
            producto.setGenero(Producto.Genero.valueOf(productoDTO.getGenero().toUpperCase()));
        }

        producto.setEsDestacado(productoDTO.getEsDestacado() != null && productoDTO.getEsDestacado());
        producto.setEsNuevo(productoDTO.getEsNuevo() != null && productoDTO.getEsNuevo());
        producto.setEnPromocion(productoDTO.getEnPromocion() != null && productoDTO.getEnPromocion());
        producto.setEstado(true);

        Producto productoSaved = productoRepository.save(producto);
        log.info("Producto creado exitosamente con ID: {}", productoSaved.getIdProducto());

        return convertirADTO(productoSaved);
    }

    /**
     * Actualizar producto existente
     */
    @Transactional
    public ProductoDTO actualizar(Integer id, ProductoDTO productoDTO) {
        log.info("Actualizando producto con ID: {}", id);

        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        if (productoDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(productoDTO.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            productoExistente.setCategoria(categoria);
        }

        if (productoDTO.getIdMarca() != null) {
            Marca marca = marcaRepository.findById(productoDTO.getIdMarca())
                    .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
            productoExistente.setMarca(marca);
        }

        productoExistente.setNombreProducto(productoDTO.getNombreProducto());
        productoExistente.setDescripcion(productoDTO.getDescripcion());
        productoExistente.setPrecioUnitario(productoDTO.getPrecioUnitario());
        productoExistente.setPrecioDescuento(productoDTO.getPrecioDescuento());
        productoExistente.setStock(productoDTO.getStock());
        productoExistente.setColor(productoDTO.getColor());
        productoExistente.setForma(productoDTO.getForma());
        productoExistente.setMaterial(productoDTO.getMaterial());

        if (productoDTO.getGenero() != null) {
            productoExistente.setGenero(Producto.Genero.valueOf(productoDTO.getGenero().toUpperCase()));
        }

        if (productoDTO.getEsDestacado() != null) {
            productoExistente.setEsDestacado(productoDTO.getEsDestacado());
        }
        if (productoDTO.getEsNuevo() != null) {
            productoExistente.setEsNuevo(productoDTO.getEsNuevo());
        }
        if (productoDTO.getEnPromocion() != null) {
            productoExistente.setEnPromocion(productoDTO.getEnPromocion());
        }

        Producto productoActualizado = productoRepository.save(productoExistente);
        log.info("Producto actualizado exitosamente");

        return convertirADTO(productoActualizado);
    }

    /**
     * Eliminar (desactivar) producto
     */
    @Transactional
    public void eliminar(Integer id) {
        log.info("Eliminando (desactivando) producto con ID: {}", id);

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        producto.setEstado(false);
        productoRepository.save(producto);
        log.info("Producto desactivado exitosamente");
    }

    /**
     * Obtener productos relacionados
     */
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerRelacionados(Integer idProducto, int limit) {
        log.info("Obteniendo productos relacionados para producto ID: {}", idProducto);

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        Pageable pageable = PageRequest.of(0, limit);
        return productoRepository.findProductosRelacionados(
                        producto.getCategoria().getIdCategoria(),
                        idProducto,
                        pageable
                ).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener filtros disponibles
     */
    @Transactional(readOnly = true)
    public Map<String, List<String>> obtenerFiltrosDisponibles() {
        log.info("Obteniendo filtros disponibles");

        Map<String, List<String>> filtros = new HashMap<>();
        filtros.put("colores", productoRepository.obtenerColoresDisponibles());
        filtros.put("formas", productoRepository.obtenerFormasDisponibles());

        return filtros;
    }

    /**
     * Convertir entidad a DTO simple
     */
    private ProductoDTO convertirADTO(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setIdProducto(producto.getIdProducto());
        dto.setNombreProducto(producto.getNombreProducto());
        dto.setDescripcion(producto.getDescripcion());
        dto.setIdCategoria(producto.getCategoria().getIdCategoria());
        dto.setNombreCategoria(producto.getCategoria().getNombreCategoria());
        dto.setIdMarca(producto.getMarca().getIdMarca());
        dto.setNombreMarca(producto.getMarca().getNombreMarca());
        dto.setPrecioUnitario(producto.getPrecioUnitario());
        dto.setPrecioDescuento(producto.getPrecioDescuento());
        dto.setStock(producto.getStock());
        dto.setColor(producto.getColor());
        dto.setForma(producto.getForma());
        dto.setMaterial(producto.getMaterial());
        dto.setGenero(producto.getGenero() != null ? producto.getGenero().name() : null);
        dto.setEsDestacado(producto.getEsDestacado());
        dto.setEsNuevo(producto.getEsNuevo());
        dto.setEnPromocion(producto.getEnPromocion());
        dto.setEstado(producto.getEstado());
        dto.setFechaCreacion(producto.getFechaCreacion());
        dto.setFechaActualizacion(producto.getFechaActualizacion());

        // Obtener imagen principal
        imagenProductoRepository.findImagenPrincipal(producto.getIdProducto())
                .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));

        return dto;
    }

    /**
     * Convertir entidad a DTO detallado
     */
    private ProductoDetalleDTO convertirADetalleDTO(Producto producto) {
        ProductoDetalleDTO dto = new ProductoDetalleDTO();
        dto.setIdProducto(producto.getIdProducto());
        dto.setNombreProducto(producto.getNombreProducto());
        dto.setDescripcion(producto.getDescripcion());
        dto.setIdCategoria(producto.getCategoria().getIdCategoria());
        dto.setNombreCategoria(producto.getCategoria().getNombreCategoria());
        dto.setIdMarca(producto.getMarca().getIdMarca());
        dto.setNombreMarca(producto.getMarca().getNombreMarca());
        dto.setPrecioUnitario(producto.getPrecioUnitario());
        dto.setPrecioDescuento(producto.getPrecioDescuento());
        dto.setStock(producto.getStock());
        dto.setColor(producto.getColor());
        dto.setForma(producto.getForma());
        dto.setMaterial(producto.getMaterial());
        dto.setGenero(producto.getGenero() != null ? producto.getGenero().name() : null);
        dto.setEsDestacado(producto.getEsDestacado());
        dto.setEsNuevo(producto.getEsNuevo());
        dto.setEnPromocion(producto.getEnPromocion());
        dto.setEstado(producto.getEstado());
        dto.setFechaCreacion(producto.getFechaCreacion());
        dto.setFechaActualizacion(producto.getFechaActualizacion());

        // Obtener todas las imágenes
        List<ImagenProducto> imagenes = imagenProductoRepository.findByProductoOrderByOrden(producto.getIdProducto());
        List<ProductoDetalleDTO.ImagenProductoDTO> imagenesDTO = imagenes.stream()
                .map(img -> new ProductoDetalleDTO.ImagenProductoDTO(
                        img.getIdImagen(),
                        img.getUrlImagen(),
                        img.getEsPrincipal(),
                        img.getOrden()
                ))
                .collect(Collectors.toList());
        dto.setImagenes(imagenesDTO);

        return dto;
    }

    /**
     * Crear respuesta paginada
     */
    private Map<String, Object> crearRespuestaPaginada(Page<Producto> pageProductos) {
        List<ProductoDTO> productos = pageProductos.getContent().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("productos", productos);
        response.put("currentPage", pageProductos.getNumber());
        response.put("totalItems", pageProductos.getTotalElements());
        response.put("totalPages", pageProductos.getTotalPages());
        response.put("pageSize", pageProductos.getSize());

        return response;
    }
}