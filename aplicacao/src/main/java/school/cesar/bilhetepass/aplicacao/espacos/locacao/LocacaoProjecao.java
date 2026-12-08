package school.cesar.bilhetepass.aplicacao.espacos.locacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoIdentificador;

public record LocacaoProjecao(LocacaoIdentificador identificador, String espaco, String locatario,
		String finalidade, int publico, LocalDateTime inicio, LocalDateTime fim, BigDecimal valor, String situacao,
		Instant solicitadaEm, @Nullable String protocolo, BigDecimal reembolso) implements IProjecao<Locacao> {
	public LocacaoProjecao(Long id, String espaco, String locatario, String finalidade, Integer publico,
			LocalDateTime inicio, LocalDateTime fim, BigDecimal valor, String situacao, Instant solicitadaEm,
			@Nullable String protocolo, BigDecimal reembolso) {
		this(new LocacaoIdentificador(id.toString()), espaco, locatario, finalidade, publico, inicio, fim, valor,
				situacao, solicitadaEm, protocolo, reembolso);
	}
}
