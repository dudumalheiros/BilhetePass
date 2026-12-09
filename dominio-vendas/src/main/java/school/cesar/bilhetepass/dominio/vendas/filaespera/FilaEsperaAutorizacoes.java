package school.cesar.bilhetepass.dominio.vendas.filaespera;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class FilaEsperaAutorizacoes extends AgregadoAutorizacoes<FilaEspera> {
	private final boolean entrar;
	private final boolean aceitarOferta;
	private final boolean recusarOferta;
	private final boolean sairDaFila;
	private final boolean ofertarVaga;
	private final boolean expirarOferta;

	public FilaEsperaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean entrar,
			boolean aceitarOferta, boolean recusarOferta, boolean sairDaFila, boolean ofertarVaga, boolean expirarOferta) {
		super(incluir, buscar, alterar, excluir);

		this.entrar = entrar;
		this.aceitarOferta = aceitarOferta;
		this.recusarOferta = recusarOferta;
		this.sairDaFila = sairDaFila;
		this.ofertarVaga = ofertarVaga;
		this.expirarOferta = expirarOferta;
	}

	public boolean getEntrar() {
		return entrar;
	}

	public boolean getAceitarOferta() {
		return aceitarOferta;
	}

	public boolean getRecusarOferta() {
		return recusarOferta;
	}

	public boolean getSairDaFila() {
		return sairDaFila;
	}

	public boolean getOfertarVaga() {
		return ofertarVaga;
	}

	public boolean getExpirarOferta() {
		return expirarOferta;
	}
}
