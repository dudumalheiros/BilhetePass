package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEquipeRepositorioJpa extends JpaRepository<EquipeJpa, EquipeJpaId> {
	boolean existsByUsuario(String usuario);
}
