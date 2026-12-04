package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Socio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SocioRepositorio extends JpaRepository<Socio, Long> {

    // Consulta derivada del nombre del método (Spring Data la implementa sola)
    boolean existsByRut(String rut);

    boolean existsByEmail(String email);
}
