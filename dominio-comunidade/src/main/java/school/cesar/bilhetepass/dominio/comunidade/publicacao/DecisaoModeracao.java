package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;

public record DecisaoModeracao(DenunciaIdentificador denuncia, Acao acao, String responsavel, String motivo, Instant instante) implements IObjetoValor {
	public enum Acao { MANTER, OCULTAR, RESTAURAR }

	public DecisaoModeracao {
		Objects.requireNonNull(denuncia);
		Objects.requireNonNull(acao);
		Validate.notBlank(responsavel, "Informe o responsável");
		Validate.notBlank(motivo, "Informe o motivo");
		Objects.requireNonNull(instante);
	}
}
