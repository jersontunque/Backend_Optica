package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.BannerDTO;
import pe.edu.cibertec.proyecto.model.Banner;
import pe.edu.cibertec.proyecto.repository.BannerRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BannerService {

    private final BannerRepository bannerRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todos los banners activos ordenados
     */
    @Transactional(readOnly = true)
    public List<BannerDTO> obtenerBannersActivos() {
        log.info("Obteniendo banners activos para hoy");
        LocalDate hoy = LocalDate.now();
        return bannerRepository.findBannersActivos(hoy).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener todos los banners (admin)
     */
    @Transactional(readOnly = true)
    public List<BannerDTO> obtenerTodos() {
        log.info("Obteniendo todos los banners");
        return bannerRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener banner por ID
     */
    @Transactional(readOnly = true)
    public BannerDTO obtenerPorId(Integer id) {
        log.info("Obteniendo banner con ID: {}", id);
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner no encontrado con ID: " + id));
        return convertirADTO(banner);
    }

    /**
     * Crear nuevo banner
     */
    @Transactional
    public BannerDTO crear(BannerDTO bannerDTO) {
        log.info("Creando nuevo banner: {}", bannerDTO.getTitulo());

        Banner banner = modelMapper.map(bannerDTO, Banner.class);
        banner.setEstado(true);
        Banner bannerSaved = bannerRepository.save(banner);

        log.info("Banner creado exitosamente con ID: {}", bannerSaved.getIdBanner());
        return convertirADTO(bannerSaved);
    }

    /**
     * Actualizar banner existente
     */
    @Transactional
    public BannerDTO actualizar(Integer id, BannerDTO bannerDTO) {
        log.info("Actualizando banner con ID: {}", id);

        Banner bannerExistente = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner no encontrado con ID: " + id));

        bannerExistente.setTitulo(bannerDTO.getTitulo());
        bannerExistente.setDescripcion(bannerDTO.getDescripcion());
        bannerExistente.setImagenUrl(bannerDTO.getImagenUrl());
        bannerExistente.setEnlace(bannerDTO.getEnlace());
        bannerExistente.setOrden(bannerDTO.getOrden());
        bannerExistente.setFechaInicio(bannerDTO.getFechaInicio());
        bannerExistente.setFechaFin(bannerDTO.getFechaFin());

        Banner bannerActualizado = bannerRepository.save(bannerExistente);
        log.info("Banner actualizado exitosamente");
        return convertirADTO(bannerActualizado);
    }

    /**
     * Eliminar (desactivar) banner
     */
    @Transactional
    public void eliminar(Integer id) {
        log.info("Eliminando (desactivando) banner con ID: {}", id);

        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner no encontrado con ID: " + id));

        banner.setEstado(false);
        bannerRepository.save(banner);
        log.info("Banner desactivado exitosamente");
    }

    /**
     * Convertir entidad a DTO
     */
    private BannerDTO convertirADTO(Banner banner) {
        return modelMapper.map(banner, BannerDTO.class);
    }
}