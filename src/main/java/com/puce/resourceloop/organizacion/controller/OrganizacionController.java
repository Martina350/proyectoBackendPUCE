package com.puce.resourceloop.organizacion.controller;

import com.puce.resourceloop.organizacion.dto.OrganizacionRequest;
import com.puce.resourceloop.organizacion.dto.OrganizacionResponse;
import com.puce.resourceloop.organizacion.service.OrganizacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de organizaciones. */
@RestController
@RequestMapping("/api/v1/organizaciones")
public class OrganizacionController {

    private final OrganizacionService service;

    public OrganizacionController(OrganizacionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizacionResponse crear(@Valid @RequestBody OrganizacionRequest request) {
        return service.crear(request);
    }
}
