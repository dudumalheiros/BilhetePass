package school.cesar.bilhetepass.ui.backend.vendas.pedido;

import java.time.Instant;

import school.cesar.bilhetepass.dominio.vendas.pedido.LeituraIngresso;

public record LeituraRecurso(String pedido, int ingresso, String titular, String lote, Instant registradoEm) {
	static LeituraRecurso de(LeituraIngresso leitura) {
		return new LeituraRecurso(leitura.getPedido().toString(), leitura.getIngresso(),
				leitura.getTitular().getNome(), leitura.getLote().toString(), leitura.getRegistradoEm());
	}
}
