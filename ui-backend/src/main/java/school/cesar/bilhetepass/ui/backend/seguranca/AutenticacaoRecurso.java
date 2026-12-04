package school.cesar.bilhetepass.ui.backend.seguranca;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoAutorizacoes;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final EventoAutorizacoes evento;
	private final ChamadoAutorizacoes chamado;
	private final PedidoAutorizacoes pedido;
	private final FilaEsperaAutorizacoes filaEspera;

	public AutenticacaoRecurso(String usuario, EventoAutorizacoes evento, ChamadoAutorizacoes chamado,
			PedidoAutorizacoes pedido, FilaEsperaAutorizacoes filaEspera) {
		super(usuario);

		this.evento = Objects.requireNonNull(evento);
		this.chamado = Objects.requireNonNull(chamado);
		this.pedido = Objects.requireNonNull(pedido);
		this.filaEspera = Objects.requireNonNull(filaEspera);
	}

	public EventoAutorizacoes getEvento() {
		return evento;
	}

	public ChamadoAutorizacoes getChamado() {
		return chamado;
	}

	public PedidoAutorizacoes getPedido() {
		return pedido;
	}

	public FilaEsperaAutorizacoes getFilaEspera() {
		return filaEspera;
	}
}
