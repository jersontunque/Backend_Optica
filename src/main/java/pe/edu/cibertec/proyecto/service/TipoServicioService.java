package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.TipoServicioDTO;
import pe.edu.cibertec.proyecto.model.TipoServicio;
import pe.edu.cibertec.proyecto.repository.TipoServicioRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TipoServicioService {

    private final TipoServicioRepository tipoServicioRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todos los tipos de servicio activos
     */
    @Transactional(readOnly = true)
    public List<TipoServicioDTO> obtenerActivos() {
        log.info("Obteniendo tipos de servicio activos");
        return tipoServicioRepository.findByEstadoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener tipo de servicio por ID
     */
    @Transactional(readOnly = true)
    public TipoServicioDTO obtenerPorId(Integer id) {
        log.info("Obteniendo tipo de servicio con ID: {}", id);
        TipoServicio tipoServicio = tipoServicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de servicio no encontrado con ID: " + id));
        return convertirADTO(tipoServicio);
    }

    /**
     * Convertir entidad a DTO
     */
    private TipoServicioDTO convertirADTO(TipoServicio tipoServicio) {
        return modelMapper.map(tipoServicio, TipoServicioDTO.class);
    }
}