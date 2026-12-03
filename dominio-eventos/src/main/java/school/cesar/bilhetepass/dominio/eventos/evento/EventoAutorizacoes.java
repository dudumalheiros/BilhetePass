package school.cesar.bilhetepass.dominio.eventos.evento;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class EventoAutorizacoes extends AgregadoAutorizacoes<Evento> {
	private final boolean publicar;
	private final boolean reagendar;
	private final boolean cancelar;

	public EventoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean publicar,
			boolean reagendar, boolean cancelar) {
		super(incluir, buscar, alterar, excluir);

		this.publicar = publicar;
		this.reagendar = reagendar;
		this.cancelar = cancelar;
	}

	public boolean getPublicar() {
		return publicar;
	}

	public boolean getReagendar() {
		return reagendar;
	}

	public boolean getCancelar() {
		return cancelar;
	}
}
