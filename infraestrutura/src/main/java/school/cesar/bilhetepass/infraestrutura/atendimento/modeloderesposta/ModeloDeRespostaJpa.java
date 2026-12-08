package school.cesar.bilhetepass.infraestrutura.atendimento.modeloderesposta;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;

@Entity
@Table(name = "MDR_MODELO_RESPOSTA")
public class ModeloDeRespostaJpa implements IAgregadoJpa<ModeloDeResposta> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MDR_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "MDR_TITULO", unique = true)
	@NotNull
	@Size(max = ModeloDeResposta.TAMANHO_TITULO)
	private String titulo;

	@Enumerated(EnumType.STRING)
	@Column(name = "MDR_TIPO")
	@NotNull
	private TipoChamado tipo;

	@Column(name = "MDR_TEXTO", length = ModeloDeResposta.TAMANHO_TEXTO)
	@NotNull
	@Size(max = ModeloDeResposta.TAMANHO_TEXTO)
	private String texto;

	@Column(name = "MDR_ATIVO")
	private boolean ativo;

	protected ModeloDeRespostaJpa() {
		titulo = "";
		tipo = TipoChamado.DUVIDA;
		texto = "";
	}

	public ModeloDeRespostaJpa(@Nullable Long identificador, String titulo, TipoChamado tipo, String texto,
			boolean ativo) {
		this.identificador = identificador;
		this.titulo = titulo;
		this.tipo = tipo;
		this.texto = texto;
		this.ativo = ativo;
	}

	public @Nullable Long getIdentificador() {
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
