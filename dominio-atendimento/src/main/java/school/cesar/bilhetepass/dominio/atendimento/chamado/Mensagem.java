package school.cesar.bilhetepass.dominio.atendimento.chamado;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IEntidade;

public final class Mensagem implements IEntidade<MensagemIdentificador> {
	private final MensagemIdentificador identificador;
	private final String autor;
	private final String texto;
	private final Instant enviadaEm;

	public Mensagem(MensagemIdentificador identificador, String autor, String texto, Instant enviadaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.autor = Validate.notBlank(autor, "Autor da mensagem em branco");
		this.texto = Validate.notBlank(texto, "Texto da mensagem em branco");
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
	}

	@Override
	public Optional<MensagemIdentificador> getIdentificador() {
		return Optional.of(identificador);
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
