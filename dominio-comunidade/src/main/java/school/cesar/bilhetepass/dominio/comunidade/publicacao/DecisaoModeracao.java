package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;

/**
 * Decisão de moderação sobre uma publicação. Comentários, perguntas e respostas
 * são moderados a partir de uma denúncia; avaliações não podem ser denunciadas e
 * são ocultadas ou restauradas diretamente pela equipe do evento, sem denúncia.
 */
public record DecisaoModeracao(Optional<DenunciaIdentificador> denuncia, Acao acao, String responsavel, String motivo, Instant instante) implements IObjetoValor {
	public enum Acao { MANTER, OCULTAR, RESTAURAR }

	public DecisaoModeracao(DenunciaIdentificador denuncia, Acao acao, String responsavel, String motivo, Instant instante) {
		this(Optional.of(denuncia), acao, responsavel, motivo, instante);
	}

	public DecisaoModeracao {
		Objects.requireNonNull(denuncia);
		Objects.requireNonNull(acao);
		Validate.notBlank(responsavel, "Informe o responsável");
		Validate.notBlank(motivo, "Informe o motivo");
		Objects.requireNonNull(instante);
	}
}
