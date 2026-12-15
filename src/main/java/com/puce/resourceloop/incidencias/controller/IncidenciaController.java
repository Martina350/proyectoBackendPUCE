package com.puce.resourceloop.incidencias.controller;

import com.puce.resourceloop.incidencias.dto.IncidenciaRequest;
import com.puce.resourceloop.incidencias.dto.IncidenciaResponse;
import com.puce.resourceloop.incidencias.service.IncidenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de incidencias. */
@RestController
@RequestMapping("/api/v1/incidencias")
public class IncidenciaController {

    private final IncidenciaService service;

    public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaResponse registrar(@Valid @RequestBody IncidenciaRequest request) {
        return service.registrar(request);
    }
}