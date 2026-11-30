package com.agendix.dto.response;

import com.agendix.enums.EstadoCita;
import com.agendix.enums.TipoEventoCita;

import java.time.OffsetDateTime;

public record HistorialCitaResponse(
        Long id,
        Long citaId,
        Long usuarioId,
        TipoEventoCita tipoEvento,
        EstadoCita estadoAnterior,
        EstadoCita estadoNuevo,
        OffsetDateTime inicioAnterior,
        OffsetDateTime finAnterior,
        OffsetDateTime inicioNuevo,
        OffsetDateTime finNuevo,
        String motivo,
        OffsetDateTime fechaCreacion
) {
}
