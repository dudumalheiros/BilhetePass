package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ILocalRepositorioJpa extends JpaRepository<LocalJpa, String> {
}
