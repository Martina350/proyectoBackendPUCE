package com.puce.resourceloop.prestamos.controller;

import com.puce.resourceloop.prestamos.dto.DevolucionRequest;
import com.puce.resourceloop.prestamos.dto.DevolucionResponse;
import com.puce.resourceloop.prestamos.dto.PrestamoResponse;
import com.puce.resourceloop.prestamos.service.PrestamoService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de entregas y devoluciones. */
@RestController
@RequestMapping("/api/v1")
public class PrestamoController {

    private final PrestamoService service;

    public PrestamoController(PrestamoService service) {
        this.service = service;
    }

    @PostMapping("/reservas/{id}/entrega")
    @ResponseStatus(HttpStatus.CREATED)
    public PrestamoResponse entregar(@PathVariable UUID id) {
        return service.entregar(id);
    }

    @PostMapping("/prestamos/{id}/devoluciones")
    @ResponseStatus(HttpStatus.CREATED)
    public DevolucionResponse devolver(@PathVariable UUID id, @Valid @RequestBody DevolucionRequest request) {
        return service.devolver(id, request);
    }
}