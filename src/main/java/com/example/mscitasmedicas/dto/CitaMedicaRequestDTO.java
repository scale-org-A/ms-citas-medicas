package com.example.mscitasmedicas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CitaMedicaRequestDTO {

    @NotBlank(message = "El nombre de la mascota es obligatorio")
    private String mascotaNombre;

    @NotBlank(message = "El nombre del propietario es obligatorio")
    private String propietarioNombre;

    @NotBlank(message = "El veterinario es obligatorio")
    private String veterinario;

    @NotBlank(message = "La fecha es obligatoria")
    private String fecha;

    @NotBlank(message = "La hora es obligatoria")
    private String hora;

    private String motivo;
}
