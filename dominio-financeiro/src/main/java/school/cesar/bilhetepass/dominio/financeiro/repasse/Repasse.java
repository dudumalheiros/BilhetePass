package school.cesar.bilhetepass.dominio.financeiro.repasse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.Dinheiro;

public record Repasse(Optional<RepasseIdentificador> identificador, String evento, String organizador,
		String chavePix, Dinheiro bruto, Dinheiro taxa, Dinheiro liquido, Situacao situacao, Instant solicitadoEm,
		Optional<Instant> decididoEm, Optional<String> responsavel, Optional<String> protocolo,
		Optional<String> motivoRecusa) implements IAgregado<RepasseIdentificador> {

	public static final BigDecimal PERCENTUAL_TAXA = BigDecimal.TEN;

	public enum Situacao {
		SOLICITADO, PAGO, RECUSADO
	}

	public Repasse {
		Objects.requireNonNull(identificador);
		Validate.notBlank(evento, "Informe o evento");
		Validate.notBlank(organizador, "Informe o organizador");
		Validate.notBlank(chavePix, "Informe a chave PIX de destino");
		Objects.requireNonNull(bruto);
		Objects.requireNonNull(taxa);
		Objects.requireNonNull(liquido);
		Objects.requireNonNull(situacao);
		Objects.requireNonNull(solicitadoEm);
		Objects.requireNonNull(decididoEm);
		Objects.requireNonNull(responsavel);
		Objects.requireNonNull(protocolo);
		Objects.requireNonNull(motivoRecusa);
	}

	public static Repasse solicitar(String evento, String organizador, String chavePix, Dinheiro arrecadado,
			Instant solicitadoEm) {
		Validate.isTrue(arrecadado.getValor().signum() > 0, "O evento não possui arrecadação a repassar");
		var taxa = arrecadado.percentual(PERCENTUAL_TAXA);
		return new Repasse(Optional.empty(), evento, organizador, chavePix, arrecadado, taxa,
				arrecadado.subtrairLimitadoAZero(taxa), Situacao.SOLICITADO, solicitadoEm, Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty());
	}

	public Repasse pagar(String responsavel, String protocolo, Instant instante) {
		Validate.validState(situacao == Situacao.SOLICITADO, "O repasse já foi analisado");
		Validate.notBlank(protocolo, "Protocolo de pagamento em branco");
		return new Repasse(identificador, evento, organizador, chavePix, bruto, taxa, liquido, Situacao.PAGO,
				solicitadoEm, Optional.of(instante), Optional.of(responsavel), Optional.of(protocolo), Optional.empty());
	}

	public Repasse recusar(String responsavel, String motivo, Instant instante) {
		Validate.validState(situacao == Situacao.SOLICITADO, "O repasse já foi analisado");
		Validate.notBlank(motivo, "Informe o motivo da recusa");
		return new Repasse(identificador, evento, organizador, chavePix, bruto, taxa, liquido, Situacao.RECUSADO,
				solicitadoEm, Optional.of(instante), Optional.of(responsavel), Optional.empty(), Optional.of(motivo));
	}

	public boolean ativo() {
		return situacao != Situacao.RECUSADO;
	}

	@Override
	public Optional<RepasseIdentificador> getIdentificador() {
		return identificador;
	}
}
