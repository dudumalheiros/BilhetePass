package school.cesar.bilhetepass.infraestrutura.atendimento.modeloderesposta;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaProjecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public interface IModeloDeRespostaRepositorioJpa extends JpaRepository<ModeloDeRespostaJpa, Long> {
	@Query("""
			select count(m) > 0
			  from ModeloDeRespostaJpa m
			 where lower(m.titulo) = lower(:titulo)
			   and (:identificadorIgnorado is null or m.identificador <> :identificadorIgnorado)
			""")
	boolean existePorTitulo(String titulo, @Nullable Long identificadorIgnorado);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaProjecao(m.identificador, m.titulo, m.tipo, m.texto, m.ativo)
			  from ModeloDeRespostaJpa m
			 where (:titulo is null or lower(m.titulo) like :titulo escape '\\')
			   and (:tipo is null or m.tipo = :tipo)
			   and (:ativo is null or m.ativo = :ativo)
			""")
	Page<ModeloDeRespostaProjecao> pesquisar(@Nullable String titulo, @Nullable TipoChamado tipo,
			@Nullable Boolean ativo, Pageable pageable);
}
