package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    long countByRol(String rol);

    boolean existsByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findBySocioId(Long socioId);
}
