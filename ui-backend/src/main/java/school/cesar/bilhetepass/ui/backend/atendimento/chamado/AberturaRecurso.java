package school.cesar.bilhetepass.ui.backend.atendimento.chamado;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.MotivoReembolso;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public record AberturaRecurso(ChamadoIdentificador identificador, PedidoIdentificador pedido, String assunto,
		TipoChamado tipo, @Nullable MotivoReembolso motivo, String texto) {
	public Optional<MotivoReembolso> getMotivo() {
		return Optional.ofNullable(motivo);
	}
}
