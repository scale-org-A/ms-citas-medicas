package com.example.mscitasmedicas.service;

import com.example.mscitasmedicas.dto.CitaMedicaRequestDTO;
import com.example.mscitasmedicas.dto.CitaMedicaResponseDTO;
import com.example.mscitasmedicas.exception.ResourceNotFoundException;
import com.example.mscitasmedicas.model.CitaMedica;
import com.example.mscitasmedicas.repository.CitaMedicaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CitaMedicaServiceTest {

    @Mock
    private CitaMedicaRepository repository;

    @InjectMocks
    private CitaMedicaService service;

    private CitaMedicaRequestDTO requestValido;

    @BeforeEach
    void setUp() {
        requestValido = new CitaMedicaRequestDTO();
        requestValido.setMascotaNombre("Firulais");
        requestValido.setPropietarioNombre("Juan Perez");
        requestValido.setVeterinario("Dra. Lopez");
        requestValido.setFecha("2026-05-10");
        requestValido.setHora("10:00");
        requestValido.setMotivo("Control anual");
    }

    @Test
    @DisplayName("programarCita debe asignar estado PROGRAMADA y persistir la cita con los datos del request")
    void programarCita_asignaEstadoProgramadaYDevuelveDTO() {
        when(repository.save(any(CitaMedica.class))).thenAnswer(inv -> {
            CitaMedica entrante = inv.getArgument(0);
            entrante.setId(1L);
            return entrante;
        });

        CitaMedicaResponseDTO resultado = service.programarCita(requestValido);

        ArgumentCaptor<CitaMedica> captor = ArgumentCaptor.forClass(CitaMedica.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo("PROGRAMADA");
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getMascotaNombre()).isEqualTo("Firulais");
        assertThat(resultado.getEstado()).isEqualTo("PROGRAMADA");
    }

    @Test
    @DisplayName("obtenerPorId debe lanzar ResourceNotFoundException cuando la cita no existe")
    void obtenerPorId_cuandoNoExiste_lanzaResourceNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
