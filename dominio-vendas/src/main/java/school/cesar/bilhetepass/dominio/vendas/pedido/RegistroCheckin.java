package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Entrada de um ingresso na portaria. Uma reversão não apaga o registro: ela o
 * marca como revertido, preservando o histórico.
 */
public final class RegistroCheckin implements IObjetoValor {
	private final Instant registradoEm;
	private final String operador;
	private final Optional<Instant> revertidoEm;
	private final Optional<String> revertidoPor;

	public RegistroCheckin(Instant registradoEm, String operador, Optional<Instant> revertidoEm,
			Optional<String> revertidoPor) {
		this.registradoEm = Objects.requireNonNull(registradoEm);
		this.operador = Validate.notBlank(operador, "Operador do check-in em branco");
		this.revertidoEm = Objects.requireNonNull(revertidoEm);
		this.revertidoPor = Objects.requireNonNull(revertidoPor);
		Validate.isTrue(this.revertidoEm.isPresent() == this.revertidoPor.isPresent(),
				"A reversão deve informar o instante e o operador");
	}

	public static RegistroCheckin registrar(Instant agora, String operador) {
		return new RegistroCheckin(agora, operador, Optional.empty(), Optional.empty());
	}

	public RegistroCheckin reverter(Instant agora, String operadorReversao) {
		Validate.validState(!isRevertido(), "O check-in já foi revertido");

		return new RegistroCheckin(registradoEm, operador, Optional.of(Objects.requireNonNull(agora)),
				Optional.of(Validate.notBlank(operadorReversao, "Operador da reversão em branco")));
	}

	public boolean isRevertido() {
		return revertidoEm.isPresent();
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}

	public String getOperador() {
		return operador;
	}

	public Optional<Instant> getRevertidoEm() {
		return revertidoEm;
	}

	public Optional<String> getRevertidoPor() {
		return revertidoPor;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (RegistroCheckin) objeto;
		return registradoEm.equals(outro.registradoEm) && operador.equals(outro.operador)
				&& revertidoEm.equals(outro.revertidoEm) && revertidoPor.equals(outro.revertidoPor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(registradoEm, operador, revertidoEm, revertidoPor);
	}
}
