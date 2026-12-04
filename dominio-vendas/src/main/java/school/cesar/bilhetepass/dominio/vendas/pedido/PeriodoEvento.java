package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Período de realização de um evento, visto pelas vendas. A portaria abre
 * {@value #ANTECEDENCIA_PORTARIA_HORAS} horas antes do início e fecha no término.
 */
public final class PeriodoEvento implements IObjetoValor {
	public static final long ANTECEDENCIA_PORTARIA_HORAS = 2;
	public static final Duration ANTECEDENCIA_PORTARIA = Duration.ofHours(ANTECEDENCIA_PORTARIA_HORAS);

	private final Instant inicio;
	private final Instant termino;
	private final ZoneId fuso;

	public PeriodoEvento(Instant inicio, Instant termino, ZoneId fuso) {
		this.inicio = Objects.requireNonNull(inicio);
		this.termino = Objects.requireNonNull(termino);
		Validate.isTrue(termino.isAfter(inicio), "O término do evento deve ser posterior ao início");
		this.fuso = Objects.requireNonNull(fuso);
	}

	public Instant getInicio() {
		return inicio;
	}

	public Instant getTermino() {
		return termino;
	}

	public Instant getAberturaPortaria() {
		return inicio.minus(ANTECEDENCIA_PORTARIA);
	}

	public boolean jaComecou(Instant agora) {
		Objects.requireNonNull(agora);

		return !agora.isBefore(inicio);
	}

	public boolean portariaAberta(Instant agora) {
		Objects.requireNonNull(agora);

		return !agora.isBefore(getAberturaPortaria()) && !agora.isAfter(termino);
	}

	/** Formata o horário no fuso do evento, por exemplo, {@code 18:30}. */
	public String formatarHorario(Instant instante) {
		Objects.requireNonNull(instante);

		return DateTimeFormatter.ofPattern("HH:mm").withZone(fuso).format(instante);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (PeriodoEvento) objeto;
		return inicio.equals(outro.inicio) && termino.equals(outro.termino) && fuso.equals(outro.fuso);
	}

	@Override
	public int hashCode() {
		return Objects.hash(inicio, termino, fuso);
	}
}
