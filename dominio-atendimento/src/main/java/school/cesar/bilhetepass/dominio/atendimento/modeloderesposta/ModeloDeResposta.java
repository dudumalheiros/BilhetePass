package school.cesar.bilhetepass.dominio.atendimento.modeloderesposta;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public final class ModeloDeResposta implements IAgregado<ModeloDeRespostaIdentificador> {
	public static final int TAMANHO_TITULO = 80;
	public static final int TAMANHO_TEXTO = 1000;
	public static final String TITULO_EM_BRANCO = "O título do modelo de resposta é obrigatório";
	public static final String TITULO_LONGO = "O título do modelo de resposta tem no máximo " + TAMANHO_TITULO
			+ " caracteres";
	public static final String TEXTO_EM_BRANCO = "O texto do modelo de resposta é obrigatório";
	public static final String TEXTO_LONGO = "O texto do modelo de resposta tem no máximo " + TAMANHO_TEXTO
			+ " caracteres";

	private final Optional<ModeloDeRespostaIdentificador> identificador;
	private final String titulo;
	private final TipoChamado tipo;
	private final String texto;
	private final boolean ativo;

	public ModeloDeResposta(Optional<ModeloDeRespostaIdentificador> identificador, String titulo, TipoChamado tipo,
			String texto, boolean ativo) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = Validate.notBlank(titulo, TITULO_EM_BRANCO).strip();
		Validate.isTrue(this.titulo.length() <= TAMANHO_TITULO, TITULO_LONGO);
		this.tipo = Objects.requireNonNull(tipo, "O tipo do modelo de resposta é obrigatório");
		this.texto = Validate.notBlank(texto, TEXTO_EM_BRANCO).strip();
		Validate.isTrue(this.texto.length() <= TAMANHO_TEXTO, TEXTO_LONGO);
		this.ativo = ativo;
	}

	@Override
	public Optional<ModeloDeRespostaIdentificador> getIdentificador() {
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

	public boolean mesmoConteudo(ModeloDeResposta outro) {
		Objects.requireNonNull(outro);

		return titulo.equals(outro.titulo) && tipo == outro.tipo && texto.equals(outro.texto);
	}
}
