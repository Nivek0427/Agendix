package com.agendix.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio.")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String nombre,

        @NotBlank(message = "El teléfono del cliente es obligatorio.")
        @Pattern(regexp = "^[0-9+ ]{7,15}$", message = "El teléfono debe contener entre 7 y 15 caracteres numéricos.")
        String telefono,

        @Email(message = "El correo electrónico del cliente no tiene un formato válido.")
        @Size(max = 150, message = "El correo electrónico no puede superar 150 caracteres.")
        String email
) {
}
