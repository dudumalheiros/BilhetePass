package school.cesar.bilhetepass.dominio.eventos.evento;

import java.time.LocalDateTime;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Periodo implements IObjetoValor {
	private final LocalDateTime inicio;
	private final LocalDateTime fim;

	public Periodo(LocalDateTime inicio, LocalDateTime fim) {
		this.inicio = Objects.requireNonNull(inicio);
		this.fim = Objects.requireNonNull(fim);

		Validate.isTrue(!fim.isBefore(inicio), "O fim do período não pode ser anterior ao início");
	}

	public boolean contem(LocalDateTime instante) {
		Objects.requireNonNull(instante);

		return !instante.isBefore(inicio) && !instante.isAfter(fim);
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public LocalDateTime getFim() {
		return fim;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Periodo) objeto;
		return inicio.equals(outro.inicio) && fim.equals(outro.fim);
	}

	@Override
	public int hashCode() {
		return Objects.hash(inicio, fim);
	}

	@Override
	public String toString() {
		return inicio + " a " + fim;
	}
}
