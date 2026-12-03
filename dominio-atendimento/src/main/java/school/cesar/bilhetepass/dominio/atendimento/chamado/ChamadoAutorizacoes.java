package school.cesar.bilhetepass.dominio.atendimento.chamado;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ChamadoAutorizacoes extends AgregadoAutorizacoes<Chamado> {
	private final boolean responder;
	private final boolean encerrar;
	private final boolean decidir;

	public ChamadoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean responder,
			boolean encerrar, boolean decidir) {
		super(incluir, buscar, alterar, excluir);

		this.responder = responder;
		this.encerrar = encerrar;
		this.decidir = decidir;
	}

	public boolean getResponder() {
		return responder;
	}

	public boolean getEncerrar() {
		return encerrar;
	}

	public boolean getDecidir() {
		return decidir;
	}
}
