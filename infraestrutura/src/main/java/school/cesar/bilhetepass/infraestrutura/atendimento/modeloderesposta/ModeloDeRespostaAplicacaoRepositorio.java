package school.cesar.bilhetepass.infraestrutura.atendimento.modeloderesposta;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaOrdenacao;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaProjecao;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.spi.IModeloDeRespostaAplicacaoRepositorio;

public class ModeloDeRespostaAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<ModeloDeRespostaProjecao, ModeloDeRespostaOrdenacao, ModeloDeRespostaConsulta>
		implements IModeloDeRespostaAplicacaoRepositorio {
	private final IModeloDeRespostaRepositorioJpa repositorioJpa;

	public ModeloDeRespostaAplicacaoRepositorio(IModeloDeRespostaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<ModeloDeRespostaProjecao> pesquisar(ModeloDeRespostaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(paraLike(consulta.getTitulo()), consulta.getTipo().orElse(null),
				consulta.getAtivo().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ModeloDeRespostaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case TITULO -> "titulo";
			case TIPO -> "tipo";
		};
	}
}
