package school.cesar.bilhetepass.ui.backend.vendas.pedido;

import java.util.List;

import org.jspecify.annotations.Nullable;

import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.RegistroCheckin;

/** Ingresso consultado pelo titular ou pelo comprador, com o código de validação e o histórico de check-in. */
public record IngressoRecurso(int ingresso, String lote, @Nullable String categoria, @Nullable String titularNome,
		@Nullable String titularContato, @Nullable String codigoValidacao, String situacao, boolean transferivel, List<RegistroCheckin> checkins) {
	static IngressoRecurso de(int numero, PedidoIngresso ingresso) {
		var titular = ingresso.getTitular();
		return new IngressoRecurso(numero, ingresso.getLote().toString(), ingresso.getCategoria().orElse(null),
				titular.map(t -> t.getNome()).orElse(null), titular.map(t -> t.getContato().toString()).orElse(null),
				ingresso.getCodigoValidacao().map(Object::toString).orElse(null), ingresso.getSituacao().name(),
				ingresso.isTransferivel(), ingresso.getCheckins());
	}
}
