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

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialProjecao(
				p.id, p.evento.identificador, p.comprador, p.categoria, p.situacao, p.inicio, p.vencimento)
			from AutorizacaoDeCategoriaEspecialJpa p where (:evento is null or p.evento.identificador = :evento) and (p.comprador = :usuario or exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.evento.identificador))
			""", countQuery = """
			select count(p) from AutorizacaoDeCategoriaEspecialJpa p where (:evento is null or p.evento.identificador = :evento) and (p.comprador = :usuario or exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.evento.identificador))
			""")
	org.springframework.data.domain.Page<school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialProjecao> pesquisar(
			@org.jspecify.annotations.Nullable String evento, String usuario, org.springframework.data.domain.Pageable pagina);
}
