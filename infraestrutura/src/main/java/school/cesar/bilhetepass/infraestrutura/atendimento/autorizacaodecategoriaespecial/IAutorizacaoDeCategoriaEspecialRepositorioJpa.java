package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import java.time.Instant;

public interface IAutorizacaoDeCategoriaEspecialRepositorioJpa extends JpaRepository<AutorizacaoDeCategoriaEspecialJpa, Long> {
	@Override
	@EntityGraph(attributePaths = {"evento"})
	Optional<AutorizacaoDeCategoriaEspecialJpa> findById(Long id);

	@Query("select count(a)>0 from AutorizacaoDeCategoriaEspecialJpa a where a.comprador=:comprador and a.evento.identificador=:evento and a.categoria=:categoria and a.situacao='APROVADA' and a.inicio<=:instante and a.vencimento>:instante")
	boolean vigente(String comprador, String evento, String categoria, Instant instante);
	@Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from AutorizacaoDeCategoriaEspecialJpa a where a.id=:id")
	Optional<AutorizacaoDeCategoriaEspecialJpa> bloquear(Long id);

	/**
	 * Uma aprovação já usada numa reserva não expirada deixa de aparecer para o
	 * comprador: cada aprovação vale para um único ingresso. A equipe continua
	 * vendo a solicitação no histórico da análise.
	 */
	String NAO_UTILIZADA_PELO_COMPRADOR = """
			and not (p.comprador = :usuario and p.situacao = 'APROVADA' and exists (
				select 1 from PedidoJpa pe join pe.ingressos i
				 where pe.comprador = p.comprador and pe.evento = p.evento.identificador
				   and i.categoria = p.categoria and i.invalido = false
				   and i.situacao in (school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.VALIDO,
				                      school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.UTILIZADO)
				   and pe.situacao <> school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.EXPIRADO))
			""";

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialProjecao(
				p.id, p.evento.identificador, p.comprador, p.categoria, p.situacao, p.inicio, p.vencimento)
			from AutorizacaoDeCategoriaEspecialJpa p where (:evento is null or p.evento.identificador = :evento) and (p.comprador = :usuario or exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.evento.identificador))
			""" + NAO_UTILIZADA_PELO_COMPRADOR, countQuery = """
			select count(p) from AutorizacaoDeCategoriaEspecialJpa p where (:evento is null or p.evento.identificador = :evento) and (p.comprador = :usuario or exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.evento.identificador))
			""" + NAO_UTILIZADA_PELO_COMPRADOR)
	org.springframework.data.domain.Page<school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialProjecao> pesquisar(
			@org.jspecify.annotations.Nullable String evento, String usuario, org.springframework.data.domain.Pageable pagina);
}
