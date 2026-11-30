package com.agendix.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServicioRequest(
        @NotBlank(message = "El nombre del servicio es obligatorio.")
        @Size(max = 120, message = "El nombre del servicio no puede superar 120 caracteres.")
        String nombre,

        @Size(max = 65535, message = "La descripción del servicio es demasiado extensa.")
        String descripcion,

        @NotNull(message = "La duración del servicio es obligatoria.")
        @Min(value = 1, message = "La duración debe ser positiva.")
        Integer duracionMinutos,

        @NotNull(message = "El precio del servicio es obligatorio.")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
        BigDecimal precio
) {
}
