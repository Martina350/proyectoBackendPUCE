package com.puce.resourceloop.reservas.controller;

import com.puce.resourceloop.reservas.dto.CrearReservaRequest;
import com.puce.resourceloop.reservas.dto.ReservaResponse;
import com.puce.resourceloop.reservas.service.ReservaService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de reservas. */
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(@Valid @RequestBody CrearReservaRequest request) {
        return service.crear(request);
    }

    @GetMapping
    public Page<ReservaResponse> listar(@PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    public ReservaResponse obtener(@PathVariable UUID id) {
        return service.obtener(id);
    }

    @PostMapping("/{id}/cancelacion")
    public ReservaResponse cancelar(@PathVariable UUID id) {
        return service.cancelar(id);
    }
}
