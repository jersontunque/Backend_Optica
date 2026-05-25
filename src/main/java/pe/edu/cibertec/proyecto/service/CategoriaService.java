package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.CategoriaDTO;
import pe.edu.cibertec.proyecto.model.Categoria;
import pe.edu.cibertec.proyecto.repository.CategoriaRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todas las categorías activas
     */
    @Transactional(readOnly = true)
    public List<CategoriaDTO> obtenerTodasActivas() {
        log.info("Obteniendo todas las categorías activas");
        return categoriaRepository.findByEstadoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener todas las categorías (activas e inactivas)
     */
    @Transactional(readOnly = true)
    public List<CategoriaDTO> obtenerTodas() {
        log.info("Obteniendo todas las categorías");
        return categoriaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener categoría por ID
     */
    @Transactional(readOnly = true)
    public CategoriaDTO obtenerPorId(Integer id) {
        log.info("Obteniendo categoría con ID: {}", id);
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));
        return convertirADTO(categoria);
    }

    /**
     * Crear nueva categoría
     */
    @Transactional
    public CategoriaDTO crear(CategoriaDTO categoriaDTO) {
        log.info("Creando nueva categoría: {}", categoriaDTO.getNombreCategoria());

        // Validar que no exista una categoría con el mismo nombre
        if (categoriaRepository.existsByNombreCategoria(categoriaDTO.getNombreCategoria())) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + categoriaDTO.getNombreCategoria());
        }

        Categoria categoria = modelMapper.map(categoriaDTO, Categoria.class);
        categoria.setEstado(true);
        Categoria categoriaSaved = categoriaRepository.save(categoria);

        log.info("Categoría creada exitosamente con ID: {}", categoriaSaved.getIdCategoria());
        return convertirADTO(categoriaSaved);
    }

    /**
     * Actualizar categoría existente
     */
    @Transactional
    public CategoriaDTO actualizar(Integer id, CategoriaDTO categoriaDTO) {
        log.info("Actualizando categoría con ID: {}", id);

        Categoria categoriaExistente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));

        // Validar nombre único (si cambió)
        if (!categoriaExistente.getNombreCategoria().equals(categoriaDTO.getNombreCategoria())) {
            if (categoriaRepository.existsByNombreCategoria(categoriaDTO.getNombreCategoria())) {
                throw new RuntimeException("Ya existe una categoría con el nombre: " + categoriaDTO.getNombreCategoria());
            }
        }

        categoriaExistente.setNombreCategoria(categoriaDTO.getNombreCategoria());
        categoriaExistente.setDescripcion(categoriaDTO.getDescripcion());
        categoriaExistente.setImagenUrl(categoriaDTO.getImagenUrl());

        Categoria categoriaActualizada = categoriaRepository.save(categoriaExistente);
        log.info("Categoría actualizada exitosamente");
        return convertirADTO(categoriaActualizada);
    }

    /**
     * Eliminar (desactivar) categoría
     */
    @Transactional
    public void eliminar(Integer id) {
        log.info("Eliminando (desactivando) categoría con ID: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));

        categoria.setEstado(false);
        categoriaRepository.save(categoria);
        log.info("Categoría desactivada exitosamente");
    }

    /**
     * Activar categoría
     */
    @Transactional
    public void activar(Integer id) {
        log.info("Activando categoría con ID: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));

        categoria.setEstado(true);
        categoriaRepository.save(categoria);
        log.info("Categoría activada exitosamente");
    }

    /**
     * Obtener categorías con productos
     */
    @Transactional(readOnly = true)
    public List<CategoriaDTO> obtenerCategoriasConProductos() {
        log.info("Obteniendo categorías con productos");
        return categoriaRepository.findCategoriasConProductos().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertir entidad a DTO
     */
    private CategoriaDTO convertirADTO(Categoria categoria) {
        CategoriaDTO dto = modelMapper.map(categoria, CategoriaDTO.class);
        // Calcular cantidad de productos si es necesario
        if (categoria.getProductos() != null) {
            dto.setCantidadProductos(categoria.getProductos().size());
        }
        return dto;
    }
}