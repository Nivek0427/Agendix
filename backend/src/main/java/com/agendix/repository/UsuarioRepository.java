package com.agendix.repository;

import com.agendix.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByIdAndNegocioId(Long usuarioId, Long negocioId);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            select u from Usuario u
            join fetch u.negocio n
            join fetch u.rol
            where u.id = :usuarioId
              and lower(u.email) = lower(:email)
              and n.id = :negocioId
            """)
    Optional<Usuario> findByIdAndEmailAndNegocio(@Param("usuarioId") Long usuarioId,
                                                  @Param("email") String email,
                                                  @Param("negocioId") Long negocioId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("""
            update Usuario u
               set u.passwordHash = :passwordHash,
                   u.updatedAt = :updatedAt
             where u.id = :usuarioId
               and lower(u.email) = lower(:email)
               and u.negocio.id = :negocioId
            """)
    int updatePasswordHashAndUpdatedAt(@Param("usuarioId") Long usuarioId,
                                       @Param("email") String email,
                                       @Param("negocioId") Long negocioId,
                                       @Param("passwordHash") String passwordHash,
                                       @Param("updatedAt") java.time.LocalDateTime updatedAt);

    @Query("""
            select u from Usuario u
            join fetch u.negocio
            join fetch u.rol
            where u.id = :usuarioId
            """)
    Optional<Usuario> findByIdWithNegocioAndRol(@Param("usuarioId") Long usuarioId);
}
