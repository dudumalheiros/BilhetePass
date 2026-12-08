package school.cesar.bilhetepass.infraestrutura.comunicacao.seguimento;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ISeguimentoRepositorioJpa extends JpaRepository<SeguimentoJpa, Long> {
	Optional<SeguimentoJpa> findBySeguidorAndOrganizador(String seguidor, String organizador);

	@Query("select s.seguidor from SeguimentoJpa s where s.organizador = :organizador order by s.seguidor")
	List<String> seguidores(String organizador);

	@Query("select s.organizador from SeguimentoJpa s where s.seguidor = :seguidor order by s.organizador")
	List<String> organizadoresSeguidos(String seguidor);
}
