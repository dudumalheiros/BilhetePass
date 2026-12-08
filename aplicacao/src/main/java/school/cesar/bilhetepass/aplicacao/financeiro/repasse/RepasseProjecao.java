package school.cesar.bilhetepass.aplicacao.financeiro.repasse;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseIdentificador;

public record RepasseProjecao(RepasseIdentificador identificador, String evento, String organizador,
		String chavePix, BigDecimal bruto, BigDecimal taxa, BigDecimal liquido, String situacao,
		Instant solicitadoEm, @Nullable String protocolo, @Nullable String motivoRecusa)
		implements IProjecao<Repasse> {
	public RepasseProjecao(Long id, String evento, String organizador, String chavePix, BigDecimal bruto,
			BigDecimal taxa, BigDecimal liquido, String situacao, Instant solicitadoEm, @Nullable String protocolo,
			@Nullable String motivoRecusa) {
		this(new RepasseIdentificador(id.toString()), evento, organizador, chavePix, bruto, taxa, liquido, situacao,
				solicitadoEm, protocolo, motivoRecusa);
	}
}
