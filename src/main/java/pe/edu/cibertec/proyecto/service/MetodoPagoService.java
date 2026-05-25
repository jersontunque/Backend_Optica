package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.MetodoPagoDTO;
import pe.edu.cibertec.proyecto.model.MetodoPago;
import pe.edu.cibertec.proyecto.repository.MetodoPagoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetodoPagoService {

    private final MetodoPagoRepository metodoPagoRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todos los métodos de pago activos
     */
    @Transactional(readOnly = true)
    public List<MetodoPagoDTO> obtenerActivos() {
        log.info("Obteniendo métodos de pago activos");
        return metodoPagoRepository.findByEstadoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener método de pago por ID
     */
    @Transactional(readOnly = true)
    public MetodoPagoDTO obtenerPorId(Integer id) {
        log.info("Obteniendo método de pago con ID: {}", id);
        MetodoPago metodoPago = metodoPagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado con ID: " + id));
        return convertirADTO(metodoPago);
    }

    /**
     * Convertir entidad a DTO
     */
    private MetodoPagoDTO convertirADTO(MetodoPago metodoPago) {
        return modelMapper.map(metodoPago, MetodoPagoDTO.class);
    }
}