package com.example.mscitasmedicas.controller;

import com.example.mscitasmedicas.dto.CitaMedicaRequestDTO;
import com.example.mscitasmedicas.dto.CitaMedicaResponseDTO;
import com.example.mscitasmedicas.service.CitaMedicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Slf4j
@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
public class CitaMedicaController {

    private final CitaMedicaService service;

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<CitaMedicaResponseDTO>>> listarTodas() {
        List<EntityModel<CitaMedicaResponseDTO>> citas = service.obtenerTodas().stream()
                .map(this::toModel)
                .toList();
        CollectionModel<EntityModel<CitaMedicaResponseDTO>> coleccion = CollectionModel.of(citas,
                linkTo(methodOn(CitaMedicaController.class).listarTodas()).withSelfRel(),
                linkTo(methodOn(CitaMedicaController.class)
                        .consultarDisponibilidad(null)).withRel("disponibilidad"));
        return ResponseEntity.ok(coleccion);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<CitaMedicaResponseDTO>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(toModel(service.obtenerPorId(id)));
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<CollectionModel<String>> consultarDisponibilidad(@RequestParam String fecha) {
        List<String> horarios = service.consultarDisponibilidad(fecha);
        CollectionModel<String> respuesta = CollectionModel.of(horarios,
                linkTo(methodOn(CitaMedicaController.class)
                        .consultarDisponibilidad(fecha)).withSelfRel(),
                linkTo(methodOn(CitaMedicaController.class).listarTodas()).withRel("citas"));
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping
    public ResponseEntity<EntityModel<CitaMedicaResponseDTO>> programarCita(
            @Valid @RequestBody CitaMedicaRequestDTO dto) {
        CitaMedicaResponseDTO creada = service.programarCita(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(creada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<CitaMedicaResponseDTO>> actualizarCita(
            @PathVariable Long id,
            @Valid @RequestBody CitaMedicaRequestDTO dto) {
        return ResponseEntity.ok(toModel(service.actualizarCita(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        service.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<CitaMedicaResponseDTO> toModel(CitaMedicaResponseDTO dto) {
        EntityModel<CitaMedicaResponseDTO> modelo = EntityModel.of(dto,
                linkTo(methodOn(CitaMedicaController.class).obtenerPorId(dto.getId())).withSelfRel(),
                linkTo(methodOn(CitaMedicaController.class).listarTodas()).withRel("citas"));
        if (!"CANCELADA".equalsIgnoreCase(dto.getEstado())) {
            modelo.add(linkTo(methodOn(CitaMedicaController.class)
                    .cancelarCita(dto.getId())).withRel("cancelar"));
        }
        return modelo;
    }
}
