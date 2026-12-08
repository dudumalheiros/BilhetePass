package school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public final class ModeloDeRespostaConsulta extends Consulta<ModeloDeRespostaOrdenacao> {
	private final Optional<String> titulo;
	private final Optional<TipoChamado> tipo;
	private final Optional<Boolean> ativo;

	public ModeloDeRespostaConsulta(Optional<ModeloDeRespostaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> titulo,
			Optional<TipoChamado> tipo, Optional<Boolean> ativo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.titulo = Objects.requireNonNull(titulo);
		this.tipo = Objects.requireNonNull(tipo);
		this.ativo = Objects.requireNonNull(ativo);
	}

	public Optional<String> getTitulo() {
		return titulo;
	}

	public Optional<TipoChamado> getTipo() {
		return tipo;
	}

	public Optional<Boolean> getAtivo() {
		return ativo;
	}
}
