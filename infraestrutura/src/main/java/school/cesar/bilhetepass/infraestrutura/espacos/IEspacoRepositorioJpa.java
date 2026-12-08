package school.cesar.bilhetepass.infraestrutura.espacos;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEspacoRepositorioJpa extends JpaRepository<EspacoJpa, String> {
}
