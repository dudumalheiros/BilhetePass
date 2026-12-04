package school.cesar.bilhetepass.ui.backend.seguranca;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final EventoAutorizacoes evento;
	private final ChamadoAutorizacoes chamado;

	public AutenticacaoRecurso(String usuario, EventoAutorizacoes evento, ChamadoAutorizacoes chamado) {
		super(usuario);

		this.evento = Objects.requireNonNull(evento);
		this.chamado = Objects.requireNonNull(chamado);
	}

	public EventoAutorizacoes getEvento() {
		return evento;
	}

	public ChamadoAutorizacoes getChamado() {
		return chamado;
	}
}
