package com.agendix.mapper;

import com.agendix.dto.response.HorarioNegocioResponse;
import com.agendix.entity.HorarioNegocio;

public final class HorarioNegocioMapper {

    private static final String[] DIAS = {"", "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};

    private HorarioNegocioMapper() {
    }

    public static HorarioNegocioResponse toResponse(HorarioNegocio horario, String mensaje) {
        return new HorarioNegocioResponse(horario.getNegocio().getId(), nombreDia(horario.getDiaSemana()),
                horario.getHoraInicio().toString(), horario.getHoraFin().toString(), mensaje);
    }

    private static String nombreDia(Byte diaSemana) {
        return diaSemana != null && diaSemana >= 1 && diaSemana <= 7 ? DIAS[diaSemana] : "DESCONOCIDO";
    }
}
