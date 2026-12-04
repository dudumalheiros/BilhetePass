package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

	@Query("""
			select c
			  from EventoJpa e
			  join e.cupons c
			 where c.codigo = :codigo
			""")
	Optional<CupomJpa> buscarCupomPorCodigo(String codigo);
}
