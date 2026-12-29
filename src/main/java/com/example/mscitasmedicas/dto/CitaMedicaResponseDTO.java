package com.example.mscitasmedicas.dto;

import lombok.Data;

@Data
public class CitaMedicaResponseDTO {

    private Long id;
    private String mascotaNombre;
    private String propietarioNombre;
    private String veterinario;
    private String fecha;
    private String hora;
    private String motivo;
    private String estado;
}
