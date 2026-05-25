package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.SucursalDTO;
import pe.edu.cibertec.proyecto.model.Sucursal;
import pe.edu.cibertec.proyecto.repository.SucursalRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SucursalService {

    private final SucursalRepository sucursalRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todas las sucursales activas
     */
    @Transactional(readOnly = true)
    public List<SucursalDTO> obtenerActivas() {
        log.info("Obteniendo sucursales activas");
        return sucursalRepository.findByEstadoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener sucursal por ID
     */
    @Transactional(readOnly = true)
    public SucursalDTO obtenerPorId(Integer id) {
        log.info("Obteniendo sucursal con ID: {}", id);
        Sucursal sucursal = sucursalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con ID: " + id));
        return convertirADTO(sucursal);
    }

    /**
     * Buscar sucursales por distrito
     */
    @Transactional(readOnly = true)
    public List<SucursalDTO> buscarPorDistrito(String distrito) {
        log.info("Buscando sucursales en distrito: {}", distrito);
        return sucursalRepository.findByDistritoAndEstadoTrue(distrito).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertir entidad a DTO
     */
    private SucursalDTO convertirADTO(Sucursal sucursal) {
        return modelMapper.map(sucursal, SucursalDTO.class);
    }
}