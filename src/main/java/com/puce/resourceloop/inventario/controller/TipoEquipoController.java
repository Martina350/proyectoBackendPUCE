package com.puce.resourceloop.inventario.controller;

import com.puce.resourceloop.inventario.dto.TipoEquipoRequest;
import com.puce.resourceloop.inventario.dto.TipoEquipoResponse;
import com.puce.resourceloop.inventario.service.TipoEquipoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de tipos de equipo. */
@RestController
@RequestMapping("/api/v1/tipos-equipo")
public class TipoEquipoController {

    private final TipoEquipoService service;

    public TipoEquipoController(TipoEquipoService service) {
        this.service = service;
    }

    @GetMapping
    public Page<TipoEquipoResponse> listar(Pageable pageable) {
        return service.listar(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TipoEquipoResponse crear(@Valid @RequestBody TipoEquipoRequest request) {
        return service.crear(request);
    }
}
