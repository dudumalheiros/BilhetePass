package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface IProgramacaoDoEventoRepositorioJpa extends JpaRepository<GradeProgramacaoJpa, GradeProgramacaoJpaId> {
	@Query("""
			select g
			  from GradeProgramacaoJpa g
			 where g.evento = :evento
			""")
	List<GradeProgramacaoJpa> buscarVersoes(String evento);

	/**
	 * Substitui, numa única transação, todas as versões gravadas da programação do
	 * evento, com seus palcos e atrações. As linhas antigas são apagadas antes da
	 * inserção, o que evita violar as chaves (código e posição) quando atrações
	 * trocam de lugar na lista.
	 */
	@Transactional
	default void substituir(String evento, List<GradeProgramacaoJpa> versoes) {
		deleteAll(buscarVersoes(evento));
		flush();
		saveAll(versoes);
	}

	@Transactional
	default void excluirVersoes(String evento) {
		deleteAll(buscarVersoes(evento));
	}
}
