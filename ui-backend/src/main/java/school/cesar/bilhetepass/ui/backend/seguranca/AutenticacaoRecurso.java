package school.cesar.bilhetepass.ui.backend.seguranca;

import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecial;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.Publicacao;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.Denuncia;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoAutorizacoes;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial> autorizacaoDeCategoriaEspecial;
	private final AgregadoAutorizacoes<Publicacao> publicacao;
	private final AgregadoAutorizacoes<Denuncia> denuncia;
	private final EventoAutorizacoes evento;
	private final ChamadoAutorizacoes chamado;
	private final PedidoAutorizacoes pedido;
	private final FilaEsperaAutorizacoes filaEspera;

	public AutenticacaoRecurso(String usuario, EventoAutorizacoes evento, ChamadoAutorizacoes chamado,
			PedidoAutorizacoes pedido, FilaEsperaAutorizacoes filaEspera,
			AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial> autorizacaoDeCategoriaEspecial,
			AgregadoAutorizacoes<Publicacao> publicacao,
			AgregadoAutorizacoes<Denuncia> denuncia) {
		super(usuario);

		this.autorizacaoDeCategoriaEspecial = Objects.requireNonNull(autorizacaoDeCategoriaEspecial);
		this.publicacao = Objects.requireNonNull(publicacao);
		this.denuncia = Objects.requireNonNull(denuncia);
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

	public AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial> getAutorizacaoDeCategoriaEspecial() {
		return autorizacaoDeCategoriaEspecial;
	}

	public AgregadoAutorizacoes<Publicacao> getPublicacao() {
		return publicacao;
	}

	public AgregadoAutorizacoes<Denuncia> getDenuncia() {
		return denuncia;
	}
}
