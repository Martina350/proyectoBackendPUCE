package com.puce.resourceloop.inventario.controller;

import com.puce.resourceloop.inventario.dto.CambioEstadoRequest;
import com.puce.resourceloop.inventario.dto.UnidadEquipoRequest;
import com.puce.resourceloop.inventario.dto.UnidadEquipoResponse;
import com.puce.resourceloop.inventario.service.UnidadEquipoService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de unidades de equipo. */
@RestController
@RequestMapping("/api/v1/unidades")
public class UnidadEquipoController {

    private final UnidadEquipoService service;

    public UnidadEquipoController(UnidadEquipoService service) {
        this.service = service;
    }

    @GetMapping
    public Page<UnidadEquipoResponse> listar(Pageable pageable) {
        return service.listar(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadEquipoResponse crear(@Valid @RequestBody UnidadEquipoRequest request) {
        return service.crear(request);
    }

    @PatchMapping("/{id}/estado")
    public UnidadEquipoResponse cambiarEstado(@PathVariable UUID id, @Valid @RequestBody CambioEstadoRequest request) {
        return service.cambiarEstado(id, request);
    }

    @GetMapping("/disponibles")
    public Page<UnidadEquipoResponse> disponibles(@RequestParam Instant desde, @RequestParam Instant hasta,
                                                  @RequestParam(required = false) UUID sedeId, Pageable pageable) {
        return service.buscarDisponibles(desde, hasta, sedeId, pageable);
    }
}
