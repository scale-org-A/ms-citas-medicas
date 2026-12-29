package com.example.mscitasmedicas.controller;

import com.example.mscitasmedicas.dto.CitaMedicaResponseDTO;
import com.example.mscitasmedicas.service.CitaMedicaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CitaMedicaController.class)
class CitaMedicaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CitaMedicaService service;

    @Test
    @DisplayName("GET /citas/{id} debe retornar 200 y el enlace HATEOAS self apuntando al recurso")
    void obtenerPorId_devuelveEnlaceSelfHateoas() throws Exception {
        CitaMedicaResponseDTO dto = new CitaMedicaResponseDTO();
        dto.setId(1L);
        dto.setMascotaNombre("Firulais");
        dto.setPropietarioNombre("Juan Perez");
        dto.setVeterinario("Dra. Lopez");
        dto.setFecha("2026-05-10");
        dto.setHora("10:00");
        dto.setEstado("PROGRAMADA");
        when(service.obtenerPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/citas/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.mascotaNombre").value("Firulais"))
                .andExpect(jsonPath("$._links.self.href",
                        org.hamcrest.Matchers.containsString("/citas/1")))
                .andExpect(jsonPath("$._links.citas.href",
                        org.hamcrest.Matchers.containsString("/citas")))
                .andExpect(jsonPath("$._links.cancelar.href",
                        org.hamcrest.Matchers.containsString("/citas/1")));
    }

    @Test
    @DisplayName("GET /citas debe retornar la coleccion HATEOAS con enlace a disponibilidad")
    void listarTodas_devuelveColeccionConEnlaceDisponibilidad() throws Exception {
        CitaMedicaResponseDTO dto = new CitaMedicaResponseDTO();
        dto.setId(7L);
        dto.setMascotaNombre("Luna");
        dto.setEstado("PROGRAMADA");
        when(service.obtenerTodas()).thenReturn(List.of(dto));

        mockMvc.perform(get("/citas").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.citaMedicaResponseDTOList[0].id").value(7))
                .andExpect(jsonPath("$._links.self.href",
                        org.hamcrest.Matchers.containsString("/citas")))
                .andExpect(jsonPath("$._links.disponibilidad.href",
                        org.hamcrest.Matchers.containsString("disponibilidad")));
    }
}
