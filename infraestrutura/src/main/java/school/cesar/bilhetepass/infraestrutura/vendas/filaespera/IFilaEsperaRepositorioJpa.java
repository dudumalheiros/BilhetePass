package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IFilaEsperaRepositorioJpa extends JpaRepository<FilaEsperaJpa, Long> {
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
}
