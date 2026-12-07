package com.incondo.repository;

import com.incondo.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @Query("""
            SELECT u FROM Usuario u
            WHERE u.cuenta.idCuenta = :idCuenta AND u.activo = true AND u.condominio.activo = true
            ORDER BY u.condominio.nombre ASC
            """)
    List<Usuario> listarAccesosActivos(Integer idCuenta);

    @Query("""
            SELECT u FROM Usuario u
            WHERE u.cuenta.idCuenta = :idCuenta AND u.condominio.idCondominio = :idCondominio
            AND u.activo = true AND u.condominio.activo = true
            """)
    Optional<Usuario> buscarAccesoActivo(Integer idCuenta, Integer idCondominio);

    Optional<Usuario> findByIdUsuarioAndActivoTrueAndCondominioActivoTrue(Integer idUsuario);

    Optional<Usuario> findByIdUsuarioAndCondominioIdCondominio(Integer idUsuario, Integer idCondominio);

    List<Usuario> findByCondominioIdCondominio(Integer idCondominio);

    List<Usuario> findByCondominioIdCondominioAndRolesNombreOrderByPersonaNombreCompletoAsc(
            Integer idCondominio, String nombreRol);

    Optional<Usuario> findByPersonaIdPersona(Integer idPersona);

    boolean existsByPersonaIdPersona(Integer idPersona);

    boolean existsByCuentaIdCuentaAndCondominioIdCondominio(Integer idCuenta, Integer idCondominio);

    long countByCuentaIdCuenta(Integer idCuenta);

    @Query("""
            SELECT u FROM Usuario u
            WHERE u.condominio.idCondominio = :idCondominio
            AND (LOWER(u.persona.nombreCompleto) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(u.cuenta.correo) LIKE LOWER(CONCAT('%', :busqueda, '%')))
            ORDER BY u.persona.nombreCompleto
            """)
    List<Usuario> buscarPorNombreOCorreo(Integer idCondominio, String busqueda);
}
