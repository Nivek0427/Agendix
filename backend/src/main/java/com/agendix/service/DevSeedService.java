package com.agendix.service;

public interface DevSeedService {

    SeedResult seed(String administradorPassword, String empleadoPassword);

    record SeedResult(String negocio, String administradorEmail, String empleadoEmail) {
    }
}
