package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;

public interface IEventoRepositorioJpa extends JpaRepository<EventoJpa, String> {
	@Query("""
			select count(e) > 0
			  from EventoJpa e
			 where lower(e.nome) = lower(:nome)
			   and (:identificadorIgnorado is null or e.identificador <> :identificadorIgnorado)
			""")
	boolean existePorNome(String nome, @Nullable String identificadorIgnorado);

	@Query("""
			select l
			  from EventoJpa e
			  join e.lotes l
			 where l.identificador = :identificador
			""")
	Optional<LoteJpa> buscarLotePorIdentificador(String identificador);


	@Query("select c from EventoJpa e join e.cupons c where e.identificador = :evento and c.codigo = :codigo")
	Optional<CupomJpa> buscarCupomDoEvento(String codigo, String evento);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao(e.identificador, e.nome, e.categoria, e.local, e.inicio, e.termino, e.situacao)
			  from EventoJpa e
			 where (:nome is null or lower(e.nome) like :nome escape '\\')
			   and (:situacao is null or e.situacao = :situacao)
			""")
	Page<EventoProjecao> pesquisar(@Nullable String nome, @Nullable SituacaoEvento situacao, Pageable pageable);
}
