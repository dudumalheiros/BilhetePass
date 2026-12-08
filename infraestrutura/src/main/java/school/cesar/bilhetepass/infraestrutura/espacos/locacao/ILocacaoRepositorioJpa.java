package school.cesar.bilhetepass.infraestrutura.espacos.locacao;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoProjecao;

public interface ILocacaoRepositorioJpa extends JpaRepository<LocacaoJpa, Long> {
	@Query("""
			select count(l) > 0 from LocacaoJpa l where l.espaco = :espaco and l.inicio < :fim and l.fim > :inicio
			and (l.situacao = 'CONFIRMADA' or (l.situacao = 'AGUARDANDO_PAGAMENTO' and l.solicitadaEm >= :validasDesde))
			""")
	boolean existeConflito(String espaco, LocalDateTime inicio, LocalDateTime fim, Instant validasDesde);

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoProjecao(
				l.id, l.espaco, l.locatario, l.finalidade, l.publico, l.inicio, l.fim, l.valor, l.situacao,
				l.solicitadaEm, l.protocolo, l.reembolso)
			from LocacaoJpa l where :todos = true or l.locatario = :usuario
			""", countQuery = "select count(l) from LocacaoJpa l where :todos = true or l.locatario = :usuario")
	Page<LocacaoProjecao> pesquisar(boolean todos, String usuario, Pageable pagina);
}
