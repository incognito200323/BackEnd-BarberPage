package com.example.BarberPage.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.BarberPage.DTO.ReservaDTO;
import com.example.BarberPage.assemblers.ReservaAssembler;
import com.example.BarberPage.model.Reserva;
import com.example.BarberPage.service.ReservaService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReservaAssembler assembler;

    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> listar() {
        List<ReservaDTO> reservas = reservaService.obtenerReservas();
        if (reservas.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        List<EntityModel<ReservaDTO>> reservaModels = reservas.stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ReservaDTO>> collectionModel = CollectionModel.of(reservaModels,
                linkTo(methodOn(ReservaController.class).listar()).withSelfRel());

        return new ResponseEntity<>(collectionModel, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            ReservaDTO dto = reservaService.buscarPorId(id);
            return ResponseEntity.ok(assembler.toModel(dto));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> registrar(@Valid @RequestBody Reserva nuevaReserva) {
        try {
            ReservaDTO dto = reservaService.guardar(nuevaReserva);
            return new ResponseEntity<>(assembler.toModel(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody Reserva reservaActualizada) {
        try {
            Reserva reservaEditada = reservaService.actualizarReserva(id, reservaActualizada);
            ReservaDTO dto = reservaService.convertirADTO(reservaEditada);
            return ResponseEntity.ok(assembler.toModel(dto));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        try {
            String mensaje = reservaService.eliminar(id);
            return new ResponseEntity<>(mensaje, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/usuario/{usuarioId}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> listarPorUsuario(@PathVariable Integer usuarioId) {
    List<ReservaDTO> reservas = reservaService.obtenerReservasPorUsuario(usuarioId);
    if (reservas.isEmpty()) {
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    List<EntityModel<ReservaDTO>> reservaModels = reservas.stream()
            .map(assembler::toModel)
            .collect(Collectors.toList());

    CollectionModel<EntityModel<ReservaDTO>> collectionModel = CollectionModel.of(reservaModels,
            linkTo(methodOn(ReservaController.class).listarPorUsuario(usuarioId)).withSelfRel());

    return new ResponseEntity<>(collectionModel, HttpStatus.OK);
    }

    @PutMapping(value = "/{id}/estado", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> actualizarEstado(
        @PathVariable Integer id,
        @RequestBody Map<String, String> body) {
    try {
        String nuevoEstado = body.get("estado");
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            return new ResponseEntity<>("El estado es obligatorio", HttpStatus.BAD_REQUEST);
        }
        ReservaDTO dto = reservaService.cambiarEstado(id, nuevoEstado);
        return ResponseEntity.ok(assembler.toModel(dto));
    } catch (RuntimeException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
    }
}
}