package com.agendix.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmpleadoRequest(
        @NotBlank(message = "El nombre del empleado es obligatorio.")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
        String nombre,

        @Pattern(regexp = "^[0-9+ ]{7,25}$", message = "El teléfono no tiene un formato válido.")
        String telefono,

        @Size(max = 100, message = "El cargo no puede superar 100 caracteres.")
        String cargo,

        Long usuarioId
) {
}
