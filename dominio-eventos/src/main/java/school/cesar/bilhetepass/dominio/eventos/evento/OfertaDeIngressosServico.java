package school.cesar.bilhetepass.dominio.eventos.evento;

import java.util.Objects;
import java.util.function.UnaryOperator;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.ILocalConsulta;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IMovimentacaoOferta;

public final class OfertaDeIngressosServico {
	private final ISegurancaServico seguranca;
	private final IEventoRepositorio eventos;
	private final IMovimentacaoOferta movimento;
	private final ILocalConsulta locais;

	public OfertaDeIngressosServico(ISegurancaServico seguranca, IEventoRepositorio eventos,
			IMovimentacaoOferta movimento, ILocalConsulta locais) {
		this.seguranca = Objects.requireNonNull(seguranca);
		this.eventos = Objects.requireNonNull(eventos);
		this.movimento = Objects.requireNonNull(movimento);
		this.locais = Objects.requireNonNull(locais);
	}

	private void autorizar(EventoIdentificador evento) {
		if (!movimento.organiza(seguranca.getUsuario(), evento)) {
			throw new NaoAutorizadoExcecao("Somente o organizador pode administrar a oferta do evento");
		}
	}

	public Evento consultar(EventoIdentificador evento) {
		autorizar(evento);
		return eventos.buscarPorIdentificador(evento);
	}

	private void alterar(EventoIdentificador id, UnaryOperator<Evento> comando) {
		autorizar(id);
		movimento.alterarOferta(id, comando);
	}

	public void cadastrarTipo(EventoIdentificador id, TipoIngresso tipo) {
		alterar(id, e -> e.comTipo(tipo, false));
	}

	public void alterarTipo(EventoIdentificador id, TipoIngresso tipo) {
		alterar(id, e -> e.comTipo(tipo, true));
	}

	public void excluirTipo(EventoIdentificador id, String codigo) {
		alterar(id, e -> e.semTipo(codigo));
	}

	public void cadastrarLote(EventoIdentificador id, Lote lote) {
		alterar(id, e -> e.comLote(lote, false, 0, locais.buscarCapacidade(e.getLocal())));
	}

	public void alterarLote(EventoIdentificador id, Lote lote) {
		alterar(id, e -> e.comLote(lote, true, movimento.contarComprometidas(lote.getIdentificador().orElseThrow()),
				locais.buscarCapacidade(e.getLocal())));
	}

	public void encerrarLote(EventoIdentificador id, LoteIdentificador lote) {
		alterar(id, e -> e.encerrarLote(lote));
	}

	public void excluirLote(EventoIdentificador id, LoteIdentificador lote) {
		alterar(id, e -> e.excluirLote(lote, movimento.possuiHistorico(lote)));
	}

	public void redistribuir(EventoIdentificador id, LoteIdentificador origem, LoteIdentificador destino, int quantidade) {
		alterar(id, e -> e.redistribuir(origem, destino, quantidade, movimento.contarComprometidas(origem)));
	}

	public void cadastrarCampanha(EventoIdentificador id, Cupom cupom) {
		alterar(id, e -> e.comCampanha(cupom, false));
	}

	public void alterarCampanha(EventoIdentificador id, Cupom cupom) {
		alterar(id, e -> e.comCampanha(cupom, true));
	}

	public void desativarCampanha(EventoIdentificador id, CupomCodigo codigo) {
		alterar(id, e -> e.desativarCampanha(codigo));
	}

	public void definirCota(EventoIdentificador id, int cota) {
		alterar(id, e -> e.comCota(cota));
	}

	public void emitirCortesia(EventoIdentificador id, String titular) {
		autorizar(id);
		Validate.notBlank(titular, "Informe o titular da cortesia");
		movimento.emitirCortesia(id, titular, e -> e.consumirCortesia(movimento.vagasDisponiveis(id)));
	}
}
