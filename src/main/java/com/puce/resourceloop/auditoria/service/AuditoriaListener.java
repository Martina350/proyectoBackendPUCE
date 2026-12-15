package com.puce.resourceloop.auditoria.service;

import com.puce.resourceloop.incidencias.api.IncidenciaRegistrada;
import com.puce.resourceloop.inventario.api.EstadoUnidadCambiado;
import com.puce.resourceloop.prestamos.api.DevolucionRegistrada;
import com.puce.resourceloop.prestamos.api.EntregaRegistrada;
import com.puce.resourceloop.reservas.api.ReservaCancelada;
import com.puce.resourceloop.reservas.api.ReservaCreada;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Escucha los eventos de los demás módulos y los registra, en la misma transacción que la operación. */
@Component
public class AuditoriaListener {

    private final AuditoriaService auditoria;

    public AuditoriaListener(AuditoriaService auditoria) {
        this.auditoria = auditoria;
    }

    @EventListener
    public void alCambiarEstadoUnidad(EstadoUnidadCambiado e) {
        auditoria.registrar("ESTADO_UNIDAD_CAMBIADO", "UnidadEquipo", e.unidadId(),
                e.codigo() + ": " + e.anterior() + " -> " + e.nuevo());
    }

    @EventListener
    public void alCrearReserva(ReservaCreada e) {
        auditoria.registrar("RESERVA_CREADA", "Reserva", e.reservaId(),
                "unidades=" + e.unidadIds() + " inicio=" + e.inicio() + " fin=" + e.fin());
    }

    @EventListener
    public void alCancelarReserva(ReservaCancelada e) {
        auditoria.registrar("RESERVA_CANCELADA", "Reserva", e.reservaId(), "unidades=" + e.unidadIds());
    }

    @EventListener
    public void alRegistrarEntrega(EntregaRegistrada e) {
        auditoria.registrar("ENTREGA_REGISTRADA", "Prestamo", e.prestamoId(),
                "reserva=" + e.reservaId() + " unidades=" + e.unidadIds());
    }

    @EventListener
    public void alRegistrarDevolucion(DevolucionRegistrada e) {
        auditoria.registrar("DEVOLUCION_REGISTRADA", "Prestamo", e.prestamoId(),
                "devolucion=" + e.devolucionId() + " unidades=" + e.unidadIds() + " completa=" + e.completa());
    }

    @EventListener
    public void alRegistrarIncidencia(IncidenciaRegistrada e) {
        auditoria.registrar("INCIDENCIA_REGISTRADA", "Incidencia", e.incidenciaId(),
                "unidad=" + e.unidadId() + " " + e.descripcion());
    }
}
