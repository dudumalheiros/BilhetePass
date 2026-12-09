package school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;

public final class ModeloDeRespostaProjecao implements IProjecao<ModeloDeResposta> {
	private final ModeloDeRespostaIdentificador identificador;
	private final String titulo;
	private final TipoChamado tipo;
	private final String texto;
	private final boolean ativo;

	public ModeloDeRespostaProjecao(Long identificador, String titulo, TipoChamado tipo, String texto, boolean ativo) {
		this.identificador = new ModeloDeRespostaIdentificador(Objects.requireNonNull(identificador).toString());
		this.titulo = Objects.requireNonNull(titulo);
		this.tipo = Objects.requireNonNull(tipo);
		this.texto = Objects.requireNonNull(texto);
		this.ativo = ativo;
	}

	public ModeloDeRespostaIdentificador getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public TipoChamado getTipo() {
		return tipo;
	}

	public String getTexto() {
		return texto;
	}

	public boolean isAtivo() {
		return ativo;
	}
}
