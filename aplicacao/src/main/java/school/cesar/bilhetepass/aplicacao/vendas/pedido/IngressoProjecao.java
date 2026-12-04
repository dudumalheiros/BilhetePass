package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso;

/**
 * Ingresso emitido, como o titular, o comprador e a equipe de entrada o enxergam.
 * O código de validação só é preenchido para quem pode consultá-lo.
 */
public record IngressoProjecao(String pedido, int ingresso, String comprador, String evento, String eventoNome,
		LocalDateTime eventoInicio, String lote, String loteNome, Optional<String> categoria,
		Optional<String> titularNome, Optional<String> titularContato, SituacaoIngresso situacao,
		Optional<String> codigoValidacao) {
	public IngressoProjecao {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(evento);
		Objects.requireNonNull(eventoNome);
		Objects.requireNonNull(eventoInicio);
		Objects.requireNonNull(lote);
		Objects.requireNonNull(loteNome);
		Objects.requireNonNull(categoria);
		Objects.requireNonNull(titularNome);
		Objects.requireNonNull(titularContato);
		Objects.requireNonNull(situacao);
		Objects.requireNonNull(codigoValidacao);
	}

	/** Construtor usado pela consulta JPQL, em que as colunas opcionais chegam nulas. */
	public IngressoProjecao(String pedido, int ingresso, String comprador, String evento, String eventoNome,
			LocalDateTime eventoInicio, String lote, String loteNome, @Nullable String categoria,
			@Nullable String titularNome, @Nullable String titularContato, SituacaoIngresso situacao,
			@Nullable String codigoValidacao) {
		this(pedido, ingresso, comprador, evento, eventoNome, eventoInicio, lote, loteNome,
				Optional.ofNullable(categoria), Optional.ofNullable(titularNome), Optional.ofNullable(titularContato),
				situacao, Optional.ofNullable(codigoValidacao));
	}

	public IngressoProjecao semCodigo() {
		return new IngressoProjecao(pedido, ingresso, comprador, evento, eventoNome, eventoInicio, lote, loteNome,
				categoria, titularNome, titularContato, situacao, Optional.empty());
	}
}
