package com.puce.resourceloop.auditoria.controller;

import com.puce.resourceloop.auditoria.dto.EventoAuditoriaResponse;
import com.puce.resourceloop.auditoria.service.AuditoriaService;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de consulta del historial de auditoria. */
@RestController
@RequestMapping("/api/v1/auditoria")
public class AuditoriaController {

    private final AuditoriaService service;

    public AuditoriaController(AuditoriaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<EventoAuditoriaResponse> listar(@RequestParam(required = false) String entidad,
                                                @RequestParam(required = false) Instant desde,
                                                @RequestParam(required = false) Instant hasta,
                                                @PageableDefault(sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(entidad, desde, hasta, pageable);
    }
}
