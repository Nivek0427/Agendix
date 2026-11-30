package com.agendix.entity;

import com.agendix.dto.response.ClienteDetalleResponse;
import com.agendix.dto.response.UsuarioResponse;
import com.agendix.enums.NombreRol;
import com.agendix.mapper.ClienteMapper;
import com.agendix.mapper.UsuarioMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class MapperTest {

    @Test
    void clienteMapperConservaDatosSinConsultarRepositorios() {
        Cliente cliente = new Cliente();
        Negocio negocio = new Negocio("Barberia Distrito 21");
        cliente.setNegocio(negocio);
        cliente.setNombre("Laura Gomez");
        cliente.setTelefono("3001234567");
        cliente.setEmail("laura@example.com");

        ClienteDetalleResponse response = ClienteMapper.toDetailResponse(cliente);

        assertNull(response.id());
        assertEquals("Laura Gomez", response.nombre());
        assertEquals("3001234567", response.telefono());
    }

    @Test
    void usuarioMapperNoExponePasswordHash() {
        Usuario usuario = new Usuario();
        usuario.setNegocio(new Negocio("Barberia Distrito 21"));
        usuario.setRol(new Rol(NombreRol.EMPLEADO));
        usuario.setNombre("Empleado Demo");
        usuario.setEmail("empleado.demo@example.com");
        usuario.setPasswordHash("hash-que-no-debe-salir");
        usuario.setActivo(true);

        UsuarioResponse response = UsuarioMapper.toResponse(usuario);

        assertEquals("empleado.demo@example.com", response.email());
        assertEquals(NombreRol.EMPLEADO, response.rol());
        assertFalse(response.toString().contains("hash-que-no-debe-salir"));
    }
}
