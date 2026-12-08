package school.cesar.bilhetepass.infraestrutura.financeiro.repasse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseProjecao;

public interface IRepasseRepositorioJpa extends JpaRepository<RepasseJpa, Long> {
	boolean existsByEventoAndSituacaoNot(String evento, String situacao);

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseProjecao(
				r.id, r.evento, r.organizador, r.chavePix, r.bruto, r.taxa, r.liquido, r.situacao, r.solicitadoEm,
				r.protocolo, r.motivoRecusa)
			from RepasseJpa r where :todos = true or r.organizador = :usuario
			""", countQuery = "select count(r) from RepasseJpa r where :todos = true or r.organizador = :usuario")
	Page<RepasseProjecao> pesquisar(boolean todos, String usuario, Pageable pagina);
}
