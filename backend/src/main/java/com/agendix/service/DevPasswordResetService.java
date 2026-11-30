package com.agendix.service;

public interface DevPasswordResetService {

    void reset(ResetCommand command);

    record ResetCommand(Long negocioId,
                        Long administradorId,
                        String administradorEmail,
                        String administradorPassword,
                        Long empleadoId,
                        String empleadoEmail,
                        String empleadoPassword) {
    }
}
