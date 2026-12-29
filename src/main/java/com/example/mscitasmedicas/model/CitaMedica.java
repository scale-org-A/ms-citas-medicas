package com.example.mscitasmedicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "CITAS_MEDICAS", schema = "ADMIN")
public class CitaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "MASCOTA_NOMBRE", nullable = false, length = 100)
    private String mascotaNombre;

    @Column(name = "PROPIETARIO_NOMBRE", nullable = false, length = 100)
    private String propietarioNombre;

    @Column(name = "VETERINARIO", nullable = false, length = 100)
    private String veterinario;

    @Column(name = "FECHA", nullable = false, length = 20)
    private String fecha;

    @Column(name = "HORA", nullable = false, length = 10)
    private String hora;

    @Column(name = "MOTIVO", length = 255)
    private String motivo;

    @Column(name = "ESTADO", length = 30)
    private String estado;
}
