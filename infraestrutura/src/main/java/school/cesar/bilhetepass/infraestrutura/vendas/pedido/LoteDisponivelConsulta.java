package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import school.cesar.bilhetepass.aplicacao.vendas.pedido.LoteDisponivelProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.ILoteDisponivelConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IOfertaFilaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@Component
public class LoteDisponivelConsulta implements ILoteDisponivelConsulta {
	private static final ZoneId FUSO = ZoneId.systemDefault();

	private final IEventoRepositorioJpa eventoRepositorioJpa;
	private final IPedidoRepositorio pedidoRepositorio;
	private final IOfertaFilaConsulta ofertaFilaConsulta;
	private final Clock relogio;

	public LoteDisponivelConsulta(IEventoRepositorioJpa eventoRepositorioJpa, IPedidoRepositorio pedidoRepositorio,
			IOfertaFilaConsulta ofertaFilaConsulta, Clock relogio) {
		this.eventoRepositorioJpa = Objects.requireNonNull(eventoRepositorioJpa);
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.ofertaFilaConsulta = Objects.requireNonNull(ofertaFilaConsulta);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	@Transactional(readOnly = true)
	public List<LoteDisponivelProjecao> listarPorEvento(String evento) {
		Objects.requireNonNull(evento);

		var eventoJpa = eventoRepositorioJpa.findById(evento)
				.orElseThrow(() -> new NoSuchElementException("Não existe evento com o identificador " + evento));
		var agora = relogio.instant();

		return eventoJpa.getLotes().stream().map(loteJpa -> {
			var identificador = new LoteIdentificador(loteJpa.getIdentificador());
			var lote = new LoteVenda(identificador, new EventoIdentificador(evento), loteJpa.getQuantidade(),
					new Dinheiro(loteJpa.getPreco()), loteJpa.getVigenciaInicio().atZone(FUSO).toInstant(),
					loteJpa.getVigenciaFim().atZone(FUSO).toInstant(), loteJpa.isEncerrado());
			var livres = lote.livres(pedidoRepositorio.contarUnidadesComprometidas(identificador),
					ofertaFilaConsulta.contarUnidadesOfertadas(identificador));
			return new LoteDisponivelProjecao(loteJpa.getIdentificador(), loteJpa.getNome(), loteJpa.getPreco(),
					loteJpa.getQuantidade(), livres, lote.isVigente(agora), loteJpa.getVigenciaInicio(),
					loteJpa.getVigenciaFim());
		}).toList();
	}
}
