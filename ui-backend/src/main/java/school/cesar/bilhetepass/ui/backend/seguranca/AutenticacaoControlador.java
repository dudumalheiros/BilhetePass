package school.cesar.bilhetepass.ui.backend.seguranca;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoServico;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private final EventoServico eventoServico;
	private final ChamadoServico chamadoServico;
	private final PedidoServico pedidoServico;
	private final FilaEsperaServico filaEsperaServico;

	public AutenticacaoControlador(ISegurancaServico segurancaServico, EventoServico eventoServico,
			ChamadoServico chamadoServico, PedidoServico pedidoServico, FilaEsperaServico filaEsperaServico) {
		super(segurancaServico);

		this.eventoServico = Objects.requireNonNull(eventoServico);
		this.chamadoServico = Objects.requireNonNull(chamadoServico);
		this.pedidoServico = Objects.requireNonNull(pedidoServico);
		this.filaEsperaServico = Objects.requireNonNull(filaEsperaServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		var evento = eventoServico.criarAutorizacoes(Optional.empty());
		var chamado = chamadoServico.criarAutorizacoes(Optional.empty());

		var pedido = pedidoServico.criarAutorizacoes(Optional.empty());
		var filaEspera = filaEsperaServico.criarAutorizacoes(Optional.empty());

		return new AutenticacaoRecurso(segurancaServico.getUsuario(), evento, chamado, pedido, filaEspera);
	}
}
