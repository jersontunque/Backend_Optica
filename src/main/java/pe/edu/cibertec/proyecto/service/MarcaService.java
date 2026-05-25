package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.MarcaDTO;
import pe.edu.cibertec.proyecto.model.Marca;
import pe.edu.cibertec.proyecto.repository.MarcaRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todas las marcas activas
     */
    @Transactional(readOnly = true)
    public List<MarcaDTO> obtenerTodasActivas() {
        log.info("Obteniendo todas las marcas activas");
        return marcaRepository.findByEstadoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener todas las marcas (activas e inactivas)
     */
    @Transactional(readOnly = true)
    public List<MarcaDTO> obtenerTodas() {
        log.info("Obteniendo todas las marcas");
        return marcaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener marca por ID
     */
    @Transactional(readOnly = true)
    public MarcaDTO obtenerPorId(Integer id) {
        log.info("Obteniendo marca con ID: {}", id);
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con ID: " + id));
        return convertirADTO(marca);
    }

    /**
     * Crear nueva marca
     */
    @Transactional
    public MarcaDTO crear(MarcaDTO marcaDTO) {
        log.info("Creando nueva marca: {}", marcaDTO.getNombreMarca());

        // Validar que no exista una marca con el mismo nombre
        if (marcaRepository.existsByNombreMarca(marcaDTO.getNombreMarca())) {
            throw new RuntimeException("Ya existe una marca con el nombre: " + marcaDTO.getNombreMarca());
        }

        Marca marca = modelMapper.map(marcaDTO, Marca.class);
        marca.setEstado(true);
        Marca marcaSaved = marcaRepository.save(marca);

        log.info("Marca creada exitosamente con ID: {}", marcaSaved.getIdMarca());
        return convertirADTO(marcaSaved);
    }

    /**
     * Actualizar marca existente
     */
    @Transactional
    public MarcaDTO actualizar(Integer id, MarcaDTO marcaDTO) {
        log.info("Actualizando marca con ID: {}", id);

        Marca marcaExistente = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con ID: " + id));

        // Validar nombre único (si cambió)
        if (!marcaExistente.getNombreMarca().equals(marcaDTO.getNombreMarca())) {
            if (marcaRepository.existsByNombreMarca(marcaDTO.getNombreMarca())) {
                throw new RuntimeException("Ya existe una marca con el nombre: " + marcaDTO.getNombreMarca());
            }
        }

        marcaExistente.setNombreMarca(marcaDTO.getNombreMarca());
        marcaExistente.setDescripcion(marcaDTO.getDescripcion());
        marcaExistente.setLogoUrl(marcaDTO.getLogoUrl());

        Marca marcaActualizada = marcaRepository.save(marcaExistente);
        log.info("Marca actualizada exitosamente");
        return convertirADTO(marcaActualizada);
    }

    /**
     * Eliminar (desactivar) marca
     */
    @Transactional
    public void eliminar(Integer id) {
        log.info("Eliminando (desactivando) marca con ID: {}", id);

        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con ID: " + id));

        marca.setEstado(false);
        marcaRepository.save(marca);
        log.info("Marca desactivada exitosamente");
    }

    /**
     * Activar marca
     */
    @Transactional
    public void activar(Integer id) {
        log.info("Activando marca con ID: {}", id);

        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con ID: " + id));

        marca.setEstado(true);
        marcaRepository.save(marca);
        log.info("Marca activada exitosamente");
    }

    /**
     * Obtener marcas con productos
     */
    @Transactional(readOnly = true)
    public List<MarcaDTO> obtenerMarcasConProductos() {
        log.info("Obteniendo marcas con productos");
        return marcaRepository.findMarcasConProductos().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertir entidad a DTO
     */
    private MarcaDTO convertirADTO(Marca marca) {
        MarcaDTO dto = modelMapper.map(marca, MarcaDTO.class);
        // Calcular cantidad de productos si es necesario
        if (marca.getProductos() != null) {
            dto.setCantidadProductos(marca.getProductos().size());
        }
        return dto;
    }
}