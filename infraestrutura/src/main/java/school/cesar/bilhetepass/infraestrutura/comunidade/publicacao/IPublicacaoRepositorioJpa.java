package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.PublicacaoProjecao;

public interface IPublicacaoRepositorioJpa extends JpaRepository<PublicacaoJpa, Long> {
	@Query("select e.identificador, e.nome from EventoJpa e where e.situacao = PUBLICADO order by lower(e.nome), e.identificador")
	java.util.List<school.cesar.bilhetepass.aplicacao.comunidade.publicacao.spi.IPublicacaoAplicacaoRepositorio.EventoDisponivel> eventosDisponiveis();

	@Query("select count(e) > 0 from EventoJpa e where e.identificador = :evento and e.situacao = PUBLICADO")
	boolean eventoDisponivel(String evento);

	@Override
	@EntityGraph(attributePaths = {"evento", "origem", "historico"})
	Optional<PublicacaoJpa> findById(Long id);

	@Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from PublicacaoJpa p where p.id=:id")
	Optional<PublicacaoJpa> bloquear(Long id);

	Optional<PublicacaoJpa> findByEventoIdentificadorAndAvaliador(String evento, String avaliador);
	@Query("select p.autor from PublicacaoJpa p where p.evento.identificador=:evento and p.avaliador is not null and p.revertida=false")
	java.util.List<String> avaliadoresAtivos(String evento);

	@Modifying(flushAutomatically=true, clearAutomatically=true)
	@Query("update PublicacaoJpa p set p.revertida=true where p.evento.identificador=:evento and p.avaliador=:autor")
	int retirarPorReversao(String evento, String autor);

	@Modifying(flushAutomatically=true, clearAutomatically=true)
	@Query("update PublicacaoJpa p set p.apagada=true where p.id=:id and p.tipo='PERGUNTA'")
	void apagarPergunta(Long id);

	String VISIVEL = """
			p.apagada = false and p.evento.situacao = PUBLICADO and p.revertida = false and not exists (
				select 1 from PublicacaoJpa x join x.historico h where x = p and h.acao = OCULTAR
				and not exists (select 1 from PublicacaoJpa y join y.historico k
					where y = p and index(k) > index(h) and k.acao = RESTAURAR))
			""";
	@Query("""
			select p from PublicacaoJpa p
			 where p.evento.identificador = :evento and p.tipo = 'AVALIACAO'
			   and p.revertida = false and p.apagada = false and exists (
				select 1 from PublicacaoJpa x join x.historico h where x = p and h.acao = OCULTAR
				and not exists (select 1 from PublicacaoJpa y join y.historico k
					where y = p and index(k) > index(h) and k.acao = RESTAURAR))
			 order by p.id
			""")
	java.util.List<PublicacaoJpa> avaliacoesOcultas(String evento);

	String FILTRO = " from PublicacaoJpa p where (:evento is null or p.evento.identificador = :evento) and " + VISIVEL;

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.comunidade.publicacao.PublicacaoProjecao(
				p.id, p.evento.identificador, p.autor, p.tipo, p.texto, p.origem.id, p.nota, p.oficial)
			""" + FILTRO, countQuery = "select count(p)" + FILTRO)
	Page<PublicacaoProjecao> pesquisar(@Nullable String evento, Pageable pagina);

	@Query("select avg(p.nota) from PublicacaoJpa p where p.evento.identificador = :evento and " + VISIVEL)
	Optional<Double> media(String evento);
}
