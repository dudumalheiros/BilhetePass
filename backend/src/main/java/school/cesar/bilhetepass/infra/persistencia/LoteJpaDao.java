package school.cesar.bilhetepass.infra.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

interface LoteJpaDao extends JpaRepository<LoteJpa, UUID> {
    Optional<LoteJpa> findByNome(String nome);
}
