package school.cesar.bilhetepass.dominio.espacos.locacao;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.Dinheiro;

public record Locacao(Optional<LocacaoIdentificador> identificador, String espaco, String locatario,
		String finalidade, int publico, LocalDateTime inicio, LocalDateTime fim, Dinheiro valor, Situacao situacao,
		Instant solicitadaEm, Optional<FormaPagamento> forma, Optional<String> protocolo, Dinheiro reembolso)
		implements IAgregado<LocacaoIdentificador> {

	public static final long MINIMO_HORAS = 2;
	public static final long MAXIMO_HORAS = 24;
	public static final long ANTECEDENCIA_MINIMA_HORAS = 48;
	public static final long PRAZO_PAGAMENTO_MINUTOS = 30;
	public static final long REEMBOLSO_TOTAL_DIAS = 7;

	public enum Situacao {
		AGUARDANDO_PAGAMENTO, CONFIRMADA, CANCELADA
	}

	public enum FormaPagamento {
		PIX, CARTAO
	}

	public Locacao {
		Objects.requireNonNull(identificador);
		Validate.notBlank(espaco, "Informe o espaço");
		Validate.notBlank(locatario, "Informe o locatário");
		Validate.notBlank(finalidade, "Informe a finalidade da locação");
		Validate.isTrue(publico > 0, "Informe o público esperado");
		Objects.requireNonNull(inicio);
		Objects.requireNonNull(fim);
		Validate.isTrue(fim.isAfter(inicio), "O término deve ser posterior ao início");
		Objects.requireNonNull(valor);
		Objects.requireNonNull(situacao);
		Objects.requireNonNull(solicitadaEm);
		Objects.requireNonNull(forma);
		Objects.requireNonNull(protocolo);
		Objects.requireNonNull(reembolso);
	}

	// Horas cobradas: o período é arredondado para cima, em horas inteiras.
	public static long horasCobradas(LocalDateTime inicio, LocalDateTime fim) {
		var minutos = Duration.between(inicio, fim).toMinutes();
		return (minutos + 59) / 60;
	}

	public static Locacao solicitar(String espaco, int capacidade, Dinheiro valorHora, String locatario,
			String finalidade, int publico, LocalDateTime inicio, LocalDateTime fim, LocalDateTime agora,
			Instant instante) {
		Validate.isTrue(publico <= capacidade, "O público esperado excede a capacidade do espaço");
		Validate.isTrue(!inicio.isBefore(agora.plusHours(ANTECEDENCIA_MINIMA_HORAS)),
				"A locação exige antecedência mínima de 48 horas");
		Validate.isTrue(fim.isAfter(inicio), "O término deve ser posterior ao início");
		var horas = horasCobradas(inicio, fim);
		Validate.isTrue(horas >= MINIMO_HORAS && horas <= MAXIMO_HORAS,
				"A locação deve durar de 2 a 24 horas");
		var valor = new Dinheiro(valorHora.getValor().multiply(BigDecimal.valueOf(horas)));
		return new Locacao(Optional.empty(), espaco, locatario, finalidade, publico, inicio, fim, valor,
				Situacao.AGUARDANDO_PAGAMENTO, instante, Optional.empty(), Optional.empty(), Dinheiro.ZERO);
	}

	public Locacao pagar(FormaPagamento formaPagamento, String protocoloPagamento, Instant instante) {
		Validate.validState(situacao == Situacao.AGUARDANDO_PAGAMENTO, "A locação não aguarda pagamento");
		Validate.validState(!instante.isAfter(solicitadaEm.plusSeconds(PRAZO_PAGAMENTO_MINUTOS * 60)),
				"O prazo de 30 minutos para pagamento expirou");
		Validate.notBlank(protocoloPagamento, "Protocolo de pagamento em branco");
		return new Locacao(identificador, espaco, locatario, finalidade, publico, inicio, fim, valor,
				Situacao.CONFIRMADA, solicitadaEm, Optional.of(formaPagamento), Optional.of(protocoloPagamento),
				Dinheiro.ZERO);
	}

	public Locacao cancelar(LocalDateTime agora) {
		Validate.validState(situacao != Situacao.CANCELADA, "A locação já foi cancelada");
		Validate.validState(agora.isBefore(inicio), "A locação já começou");
		var reembolsado = Dinheiro.ZERO;
		if (situacao == Situacao.CONFIRMADA) {
			if (!agora.isAfter(inicio.minusDays(REEMBOLSO_TOTAL_DIAS))) {
				reembolsado = valor;
			} else if (!agora.isAfter(inicio.minusHours(ANTECEDENCIA_MINIMA_HORAS))) {
				reembolsado = valor.metade();
			}
		}
		return new Locacao(identificador, espaco, locatario, finalidade, publico, inicio, fim, valor,
				Situacao.CANCELADA, solicitadaEm, forma, protocolo, reembolsado);
	}

	@Override
	public Optional<LocacaoIdentificador> getIdentificador() {
		return identificador;
	}
}
