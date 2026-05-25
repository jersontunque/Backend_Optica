package pe.edu.cibertec.proyecto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.proyecto.dto.CitaDTO;
import pe.edu.cibertec.proyecto.dto.CrearCitaRequest;
import pe.edu.cibertec.proyecto.dto.SucursalDTO;
import pe.edu.cibertec.proyecto.dto.TipoServicioDTO;
import pe.edu.cibertec.proyecto.model.Cita;
import pe.edu.cibertec.proyecto.model.Sucursal;
import pe.edu.cibertec.proyecto.model.TipoServicio;
import pe.edu.cibertec.proyecto.repository.CitaRepository;
import pe.edu.cibertec.proyecto.repository.SucursalRepository;
import pe.edu.cibertec.proyecto.repository.TipoServicioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitaService {

    private final CitaRepository citaRepository;
    private final SucursalRepository sucursalRepository;
    private final TipoServicioRepository tipoServicioRepository;
    private final ModelMapper modelMapper;

    /**
     * Crear nueva cita
     */
    @Transactional
    public CitaDTO crearCita(CrearCitaRequest request) {
        log.info("Creando cita para usuario: {}", request.getIdUsuario());

        // Validar fecha (no puede ser en el pasado)
        if (request.getFechaCita().isBefore(LocalDate.now())) {
            throw new RuntimeException("No se pueden agendar citas en fechas pasadas");
        }

        // Validar que la sucursal existe
        Sucursal sucursal = sucursalRepository.findById(request.getIdSucursal())
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada"));

        // Validar que el tipo de servicio existe
        TipoServicio tipoServicio = tipoServicioRepository.findById(request.getIdTipoServicio())
                .orElseThrow(() -> new RuntimeException("Tipo de servicio no encontrado"));

        // Validar disponibilidad de horario
        if (citaRepository.existeCitaEnHorario(request.getIdSucursal(), request.getFechaCita(), request.getHoraCita())) {
            throw new RuntimeException("El horario seleccionado ya está ocupado. Por favor, elige otro horario.");
        }

        // Crear la cita
        Cita cita = new Cita();
        cita.setNumeroCita(generarNumeroCita());
        cita.setIdUsuario(request.getIdUsuario());
        cita.setSucursal(sucursal);
        cita.setTipoServicio(tipoServicio);
        cita.setFechaCita(request.getFechaCita());
        cita.setHoraCita(request.getHoraCita());
        cita.setEstadoCita(Cita.EstadoCita.PROGRAMADA);
        cita.setNotas(request.getNotas());

        Cita citaGuardada = citaRepository.save(cita);
        log.info("Cita creada con número: {}", citaGuardada.getNumeroCita());

        return convertirADTO(citaGuardada);
    }

    /**
     * Obtener citas de un usuario
     */
    @Transactional(readOnly = true)
    public List<CitaDTO> obtenerCitasUsuario(Integer idUsuario) {
        log.info("Obteniendo citas del usuario: {}", idUsuario);
        return citaRepository.findByUsuario(idUsuario).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener citas programadas de un usuario
     */
    @Transactional(readOnly = true)
    public List<CitaDTO> obtenerCitasProgramadas(Integer idUsuario) {
        log.info("Obteniendo citas programadas del usuario: {}", idUsuario);
        return citaRepository.findByUsuarioAndEstado(idUsuario, Cita.EstadoCita.PROGRAMADA).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener cita por número
     */
    @Transactional(readOnly = true)
    public CitaDTO obtenerPorNumero(String numeroCita) {
        log.info("Obteniendo cita con número: {}", numeroCita);
        Cita cita = citaRepository.findByNumeroCita(numeroCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con número: " + numeroCita));
        return convertirADTO(cita);
    }

    /**
     * Cancelar cita
     */
    @Transactional
    public void cancelarCita(Integer idCita, Integer idUsuario) {
        log.info("Cancelando cita ID: {}", idCita);

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        // Verificar que la cita pertenece al usuario
        if (!cita.getIdUsuario().equals(idUsuario)) {
            throw new RuntimeException("No tienes permiso para cancelar esta cita");
        }

        // Verificar que la cita se puede cancelar
        if (cita.getEstadoCita() == Cita.EstadoCita.CANCELADA) {
            throw new RuntimeException("La cita ya está cancelada");
        }

        if (cita.getEstadoCita() == Cita.EstadoCita.COMPLETADA) {
            throw new RuntimeException("No se puede cancelar una cita completada");
        }

        cita.setEstadoCita(Cita.EstadoCita.CANCELADA);
        citaRepository.save(cita);
        log.info("Cita cancelada exitosamente");
    }

    /**
     * Obtener horarios disponibles para una fecha y sucursal
     */
    @Transactional(readOnly = true)
    public List<LocalTime> obtenerHorariosDisponibles(Integer idSucursal, LocalDate fecha) {
        log.info("Obteniendo horarios disponibles para sucursal {} en fecha {}", idSucursal, fecha);

        // Horario de atención: 9:00 AM a 7:00 PM
        List<LocalTime> todosLosHorarios = new ArrayList<>();
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFin = LocalTime.of(19, 0);

        // Generar horarios cada 30 minutos
        LocalTime hora = horaInicio;
        while (hora.isBefore(horaFin)) {
            todosLosHorarios.add(hora);
            hora = hora.plusMinutes(30);
        }

        // Obtener citas ocupadas
        List<Cita> citasOcupadas = citaRepository.findCitasPorSucursalYFecha(idSucursal, fecha);
        List<LocalTime> horariosOcupados = citasOcupadas.stream()
                .map(Cita::getHoraCita)
                .collect(Collectors.toList());

        // Filtrar horarios disponibles
        return todosLosHorarios.stream()
                .filter(h -> !horariosOcupados.contains(h))
                .collect(Collectors.toList());
    }

    /**
     * Generar número único de cita
     */
    private String generarNumeroCita() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        String numeroCita = "CIT-" + timestamp + random;

        // Verificar que no exista
        while (citaRepository.existsByNumeroCita(numeroCita)) {
            random = String.format("%04d", new Random().nextInt(10000));
            numeroCita = "CIT-" + timestamp + random;
        }

        return numeroCita;
    }

    /**
     * Convertir entidad a DTO
     */
    private CitaDTO convertirADTO(Cita cita) {
        CitaDTO dto = new CitaDTO();
        dto.setIdCita(cita.getIdCita());
        dto.setNumeroCita(cita.getNumeroCita());
        dto.setIdUsuario(cita.getIdUsuario());
        dto.setFechaCita(cita.getFechaCita());
        dto.setHoraCita(cita.getHoraCita());
        dto.setEstadoCita(cita.getEstadoCita().name());
        dto.setNotas(cita.getNotas());
        dto.setFechaCreacion(cita.getFechaCreacion());
        dto.setFechaActualizacion(cita.getFechaActualizacion());

        // Convertir sucursal
        SucursalDTO sucursalDTO = modelMapper.map(cita.getSucursal(), SucursalDTO.class);
        dto.setSucursal(sucursalDTO);

        // Convertir tipo de servicio
        TipoServicioDTO tipoServicioDTO = modelMapper.map(cita.getTipoServicio(), TipoServicioDTO.class);
        dto.setTipoServicio(tipoServicioDTO);

        return dto;
    }
}