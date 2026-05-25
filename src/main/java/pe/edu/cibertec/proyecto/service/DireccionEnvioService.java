package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.DireccionEnvioDTO;
import pe.edu.cibertec.proyecto.model.DireccionEnvio;
import pe.edu.cibertec.proyecto.repository.DireccionEnvioRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DireccionEnvioService {

    private final DireccionEnvioRepository direccionEnvioRepository;
    private final ModelMapper modelMapper;

    /**
     * Obtener todas las direcciones de un usuario
     */
    @Transactional(readOnly = true)
    public List<DireccionEnvioDTO> obtenerPorUsuario(Integer idUsuario) {
        log.info("Obteniendo direcciones del usuario: {}", idUsuario);
        return direccionEnvioRepository.findByUsuario(idUsuario).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener dirección por ID
     */
    @Transactional(readOnly = true)
    public DireccionEnvioDTO obtenerPorId(Integer id) {
        log.info("Obteniendo dirección con ID: {}", id);
        DireccionEnvio direccion = direccionEnvioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada con ID: " + id));
        return convertirADTO(direccion);
    }

    /**
     * Obtener dirección principal del usuario
     */
    @Transactional(readOnly = true)
    public DireccionEnvioDTO obtenerDireccionPrincipal(Integer idUsuario) {
        log.info("Obteniendo dirección principal del usuario: {}", idUsuario);
        return direccionEnvioRepository.findDireccionPrincipal(idUsuario)
                .map(this::convertirADTO)
                .orElse(null);
    }

    /**
     * Crear nueva dirección
     */
    @Transactional
    public DireccionEnvioDTO crear(DireccionEnvioDTO direccionDTO) {
        log.info("Creando nueva dirección para usuario: {}", direccionDTO.getIdUsuario());

        DireccionEnvio direccion = modelMapper.map(direccionDTO, DireccionEnvio.class);
        direccion.setEstado(true);

        // Si se marca como principal, quitar la marca de las otras direcciones
        if (Boolean.TRUE.equals(direccionDTO.getEsPrincipal())) {
            desmarcarDireccionesPrincipales(direccionDTO.getIdUsuario());
        }

        DireccionEnvio direccionGuardada = direccionEnvioRepository.save(direccion);
        log.info("Dirección creada exitosamente con ID: {}", direccionGuardada.getIdDireccion());

        return convertirADTO(direccionGuardada);
    }

    /**
     * Actualizar dirección existente
     */
    @Transactional
    public DireccionEnvioDTO actualizar(Integer id, DireccionEnvioDTO direccionDTO) {
        log.info("Actualizando dirección con ID: {}", id);

        DireccionEnvio direccionExistente = direccionEnvioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada con ID: " + id));

        // Verificar que la dirección pertenece al usuario
        if (!direccionExistente.getIdUsuario().equals(direccionDTO.getIdUsuario())) {
            throw new RuntimeException("No tienes permiso para modificar esta dirección");
        }

        // Actualizar campos
        direccionExistente.setNombreDestinatario(direccionDTO.getNombreDestinatario());
        direccionExistente.setTelefonoDestinatario(direccionDTO.getTelefonoDestinatario());
        direccionExistente.setDepartamento(direccionDTO.getDepartamento());
        direccionExistente.setProvincia(direccionDTO.getProvincia());
        direccionExistente.setDistrito(direccionDTO.getDistrito());
        direccionExistente.setDireccionLinea1(direccionDTO.getDireccionLinea1());
        direccionExistente.setDireccionLinea2(direccionDTO.getDireccionLinea2());
        direccionExistente.setReferencia(direccionDTO.getReferencia());
        direccionExistente.setCodigoPostal(direccionDTO.getCodigoPostal());

        // Si se marca como principal, quitar la marca de las otras
        if (Boolean.TRUE.equals(direccionDTO.getEsPrincipal()) && !Boolean.TRUE.equals(direccionExistente.getEsPrincipal())) {
            desmarcarDireccionesPrincipales(direccionDTO.getIdUsuario());
        }
        direccionExistente.setEsPrincipal(direccionDTO.getEsPrincipal());

        DireccionEnvio direccionActualizada = direccionEnvioRepository.save(direccionExistente);
        log.info("Dirección actualizada exitosamente");

        return convertirADTO(direccionActualizada);
    }

    /**
     * Eliminar (desactivar) dirección
     */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        log.info("Eliminando dirección con ID: {}", id);

        DireccionEnvio direccion = direccionEnvioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada con ID: " + id));

        // Verificar que la dirección pertenece al usuario
        if (!direccion.getIdUsuario().equals(idUsuario)) {
            throw new RuntimeException("No tienes permiso para eliminar esta dirección");
        }

        direccion.setEstado(false);
        direccionEnvioRepository.save(direccion);
        log.info("Dirección desactivada exitosamente");
    }

    /**
     * Establecer una dirección como principal
     */
    @Transactional
    public void establecerComoPrincipal(Integer id, Integer idUsuario) {
        log.info("Estableciendo dirección {} como principal", id);

        DireccionEnvio direccion = direccionEnvioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada con ID: " + id));

        // Verificar que la dirección pertenece al usuario
        if (!direccion.getIdUsuario().equals(idUsuario)) {
            throw new RuntimeException("No tienes permiso para modificar esta dirección");
        }

        // Quitar la marca principal de todas las direcciones del usuario
        desmarcarDireccionesPrincipales(idUsuario);

        // Marcar esta como principal
        direccion.setEsPrincipal(true);
        direccionEnvioRepository.save(direccion);
        log.info("Dirección establecida como principal exitosamente");
    }

    /**
     * Quitar la marca de principal de todas las direcciones del usuario
     */
    private void desmarcarDireccionesPrincipales(Integer idUsuario) {
        List<DireccionEnvio> direcciones = direccionEnvioRepository.findByUsuario(idUsuario);
        direcciones.forEach(d -> {
            if (Boolean.TRUE.equals(d.getEsPrincipal())) {
                d.setEsPrincipal(false);
                direccionEnvioRepository.save(d);
            }
        });
    }

    /**
     * Convertir entidad a DTO
     */
    private DireccionEnvioDTO convertirADTO(DireccionEnvio direccion) {
        return modelMapper.map(direccion, DireccionEnvioDTO.class);
    }
}