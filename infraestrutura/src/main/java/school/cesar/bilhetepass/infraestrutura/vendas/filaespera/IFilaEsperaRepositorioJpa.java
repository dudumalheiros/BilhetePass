package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;
import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IFilaEsperaRepositorioJpa extends JpaRepository<FilaEsperaJpa, Long> {
	boolean existsByLote(String lote);

	@Query("""
			select count(f) > 0
			  from FilaEsperaJpa f
			 where f.comprador = :comprador
			   and f.lote = :lote
			   and f.situacao in (school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.AGUARDANDO,
			                      school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.OFERTADA)
			""")
	boolean existeAtivaPorCompradorELote(String comprador, String lote);

	@Query("""
			select count(f) > 0
			  from FilaEsperaJpa f
			 where f.lote = :lote
			   and f.situacao = school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.AGUARDANDO
			""")
	boolean existeAguardandoPorLote(String lote);

	@Query("""
			select f
			  from FilaEsperaJpa f
			 where f.lote = :lote
			   and f.situacao = school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.AGUARDANDO
			 order by f.entradaEm asc, f.identificador asc
			 limit 1
			""")
	Optional<FilaEsperaJpa> buscarPrimeiraAguardandoPorLote(String lote);

	@Query("""
			select count(f)
			  from FilaEsperaJpa f
			 where f.lote = :lote
			   and f.entradaEm < :entradaEm
			   and f.situacao in (school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.AGUARDANDO,
			                      school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.OFERTADA)
			""")
	int contarAtivasAnteriores(String lote, Instant entradaEm);

	@Query("""
			select count(f)
			  from FilaEsperaJpa f
			 where f.lote = :lote
			   and f.situacao = school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.OFERTADA
			""")
	int contarOfertasAtivasPorLote(String lote);

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaProjecao(
			       cast(f.identificador as string), f.comprador, f.lote, f.entradaEm, f.situacao, f.ofertaVenceEm)
			  from FilaEsperaJpa f
			 where (:comprador is null or f.comprador = :comprador)
			   and (:lote is null or f.lote = :lote)
			   and (:situacao is null or f.situacao = :situacao)
			""", countQuery = """
			select count(f)
			  from FilaEsperaJpa f
			 where (:comprador is null or f.comprador = :comprador)
			   and (:lote is null or f.lote = :lote)
			   and (:situacao is null or f.situacao = :situacao)
			""")
	org.springframework.data.domain.Page<school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaProjecao> pesquisar(
			@org.jspecify.annotations.Nullable String comprador, @org.jspecify.annotations.Nullable String lote,
			@org.jspecify.annotations.Nullable SituacaoFilaEspera situacao,
			org.springframework.data.domain.Pageable pageable);

	@Query("""
			select f.identificador
			  from FilaEsperaJpa f
			 where f.situacao = school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.OFERTADA
			   and f.ofertaVenceEm <= :agora
			 order by f.ofertaVenceEm asc
			""")
	java.util.List<Long> listarIdentificadoresDeOfertasVencidas(Instant agora);
}
