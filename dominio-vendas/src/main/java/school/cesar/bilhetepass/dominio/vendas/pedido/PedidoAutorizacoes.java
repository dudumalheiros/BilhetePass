package school.cesar.bilhetepass.dominio.vendas.pedido;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class PedidoAutorizacoes extends AgregadoAutorizacoes<Pedido> {
	private final boolean reservar;
	private final boolean informarTitular;
	private final boolean aplicarCupom;
	private final boolean pagarComCartao;
	private final boolean gerarCobrancaPix;
	private final boolean recusarPagamento;
	private final boolean aprovarPagamento;
	private final boolean confirmarPix;
	private final boolean expirar;

	public PedidoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean reservar,
			boolean informarTitular, boolean aplicarCupom, boolean pagarComCartao, boolean gerarCobrancaPix,
			boolean recusarPagamento, boolean aprovarPagamento, boolean confirmarPix, boolean expirar) {
		super(incluir, buscar, alterar, excluir);

		this.reservar = reservar;
		this.informarTitular = informarTitular;
		this.aplicarCupom = aplicarCupom;
		this.pagarComCartao = pagarComCartao;
		this.gerarCobrancaPix = gerarCobrancaPix;
		this.recusarPagamento = recusarPagamento;
		this.aprovarPagamento = aprovarPagamento;
		this.confirmarPix = confirmarPix;
		this.expirar = expirar;
	}

	public boolean getReservar() {
		return reservar;
	}

	public boolean getInformarTitular() {
		return informarTitular;
	}

	public boolean getAplicarCupom() {
		return aplicarCupom;
	}

	public boolean getPagarComCartao() {
		return pagarComCartao;
	}

	public boolean getGerarCobrancaPix() {
		return gerarCobrancaPix;
	}

	public boolean getRecusarPagamento() {
		return recusarPagamento;
	}

	public boolean getAprovarPagamento() {
		return aprovarPagamento;
	}

	public boolean getConfirmarPix() {
		return confirmarPix;
	}

	public boolean getExpirar() {
		return expirar;
	}
}
