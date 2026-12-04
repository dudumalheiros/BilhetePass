package school.cesar.bilhetepass.ui.backend.atendimento.chamado;

import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public record AberturaRecurso(ChamadoIdentificador identificador, PedidoIdentificador pedido, TipoChamado tipo,
		String texto) {
}
