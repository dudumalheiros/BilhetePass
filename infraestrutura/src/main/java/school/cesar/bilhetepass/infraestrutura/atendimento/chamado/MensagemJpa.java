package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.atendimento.chamado.MensagemIdentificador;

@Entity
@Table(name = "MSG_MENSAGEM")
public class MensagemJpa {
	@Id
	@Column(name = "MSG_ID", updatable = false)
	@NotNull
	@Size(max = MensagemIdentificador.TAMANHO)
	private String identificador;

	@Column(name = "MSG_AUTOR")
	@NotNull
	@Size(max = 100)
	private String autor;

	@Column(name = "MSG_TEXTO")
	@NotNull
	@Size(max = 2000)
	private String texto;

	@Column(name = "MSG_ENVIADA_EM")
	@NotNull
	private Instant enviadaEm;

	protected MensagemJpa() {
	}

	public MensagemJpa(String identificador, String autor, String texto, Instant enviadaEm) {
		this.identificador = identificador;
		this.autor = autor;
		this.texto = texto;
		this.enviadaEm = enviadaEm;
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getAutor() {
		return autor;
	}

	public String getTexto() {
		return texto;
	}

	public Instant getEnviadaEm() {
		return enviadaEm;
	}
}
