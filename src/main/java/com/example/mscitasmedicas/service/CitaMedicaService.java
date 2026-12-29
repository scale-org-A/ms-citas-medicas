package com.example.mscitasmedicas.service;

import com.example.mscitasmedicas.dto.CitaMedicaRequestDTO;
import com.example.mscitasmedicas.dto.CitaMedicaResponseDTO;
import com.example.mscitasmedicas.exception.ResourceNotFoundException;
import com.example.mscitasmedicas.model.CitaMedica;
import com.example.mscitasmedicas.repository.CitaMedicaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CitaMedicaService {

    private final CitaMedicaRepository repository;

    private static final List<String> HORARIOS_DISPONIBLES = Arrays.asList(
            "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00"
    );

    public List<CitaMedicaResponseDTO> obtenerTodas() {
        log.info("Obteniendo todas las citas medicas");
        return repository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public CitaMedicaResponseDTO obtenerPorId(Long id) {
        log.info("Buscando cita medica con ID: {}", id);
        CitaMedica cita = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cita medica no encontrada con ID: " + id));
        return toResponseDTO(cita);
    }

    public List<String> consultarDisponibilidad(String fecha) {
        log.info("Consultando disponibilidad para fecha: {}", fecha);
        List<String> horasOcupadas = repository.findByFecha(fecha).stream()
                .filter(c -> !"CANCELADA".equalsIgnoreCase(c.getEstado()))
                .map(CitaMedica::getHora)
                .collect(Collectors.toList());
        return HORARIOS_DISPONIBLES.stream()
                .filter(h -> !horasOcupadas.contains(h))
                .collect(Collectors.toList());
    }

    public CitaMedicaResponseDTO programarCita(CitaMedicaRequestDTO dto) {
        log.info("Programando nueva cita para mascota: {}", dto.getMascotaNombre());
        CitaMedica cita = new CitaMedica();
        cita.setMascotaNombre(dto.getMascotaNombre());
        cita.setPropietarioNombre(dto.getPropietarioNombre());
        cita.setVeterinario(dto.getVeterinario());
        cita.setFecha(dto.getFecha());
        cita.setHora(dto.getHora());
        cita.setMotivo(dto.getMotivo());
        cita.setEstado("PROGRAMADA");
        CitaMedica guardada = repository.save(cita);
        log.debug("Cita guardada con ID: {}", guardada.getId());
        return toResponseDTO(guardada);
    }

    public CitaMedicaResponseDTO actualizarCita(Long id, CitaMedicaRequestDTO dto) {
        log.info("Actualizando cita medica con ID: {}", id);
        CitaMedica cita = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cita medica no encontrada con ID: " + id));
        cita.setMascotaNombre(dto.getMascotaNombre());
        cita.setPropietarioNombre(dto.getPropietarioNombre());
        cita.setVeterinario(dto.getVeterinario());
        cita.setFecha(dto.getFecha());
        cita.setHora(dto.getHora());
        cita.setMotivo(dto.getMotivo());
        return toResponseDTO(repository.save(cita));
    }

    public void cancelarCita(Long id) {
        log.info("Cancelando cita medica con ID: {}", id);
        CitaMedica cita = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cita medica no encontrada con ID: " + id));
        cita.setEstado("CANCELADA");
        repository.save(cita);
    }

    private CitaMedicaResponseDTO toResponseDTO(CitaMedica cita) {
        CitaMedicaResponseDTO dto = new CitaMedicaResponseDTO();
        dto.setId(cita.getId());
        dto.setMascotaNombre(cita.getMascotaNombre());
        dto.setPropietarioNombre(cita.getPropietarioNombre());
        dto.setVeterinario(cita.getVeterinario());
        dto.setFecha(cita.getFecha());
        dto.setHora(cita.getHora());
        dto.setMotivo(cita.getMotivo());
        dto.setEstado(cita.getEstado());
        return dto;
    }
}
