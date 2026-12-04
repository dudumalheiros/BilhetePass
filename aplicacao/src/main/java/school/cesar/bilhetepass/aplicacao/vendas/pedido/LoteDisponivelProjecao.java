package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Situação de venda de um lote: preço, vigência e unidades ainda livres para
 * reserva, já descontadas as unidades em pedidos e as separadas para ofertas da
 * fila de espera.
 */
public record LoteDisponivelProjecao(String identificador, String nome, BigDecimal preco, int quantidade, int livres,
		boolean vigente, LocalDateTime vigenciaInicio, LocalDateTime vigenciaFim) {
	public LoteDisponivelProjecao {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(nome);
		Objects.requireNonNull(preco);
		Objects.requireNonNull(vigenciaInicio);
		Objects.requireNonNull(vigenciaFim);
	}

	public boolean isEsgotado() {
		return livres <= 0;
	}
}
