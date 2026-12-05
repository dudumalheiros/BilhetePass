package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.PeriodoEvento;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoEvento;
import school.cesar.bilhetepass.dominio.vendas.pedido.TipoDesconto;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@Component("eventoConsultaVendas")
public class EventoConsulta implements school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEventoConsulta {
	private static final ZoneId FUSO = ZoneId.systemDefault();

	private final IEventoRepositorioJpa repositorioJpa;

	public EventoConsulta(IEventoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public SituacaoEvento buscarSituacao(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		var entidadeJpa = repositorioJpa.findById(evento.toString())
				.orElseThrow(() -> new NoSuchElementException("Não existe evento com o identificador " + evento));

		return switch (entidadeJpa.getSituacao()) {
			case RASCUNHO -> SituacaoEvento.RASCUNHO;
			case PUBLICADO -> SituacaoEvento.PUBLICADO;
			case CANCELADO -> SituacaoEvento.CANCELADO;
		};
	}

	@Override
	public LoteVenda buscarLote(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		var entidadeJpa = repositorioJpa.buscarLotePorIdentificador(lote.toString())
				.orElseThrow(() -> new NoSuchElementException("Não existe lote com o identificador " + lote));
		var evento = repositorioJpa.findAll().stream()
				.filter(candidato -> candidato.getLotes().stream()
						.anyMatch(candidata -> candidata.getIdentificador().equals(lote.toString())))
				.findFirst()
				.orElseThrow(() -> new NoSuchElementException("Não existe evento para o lote " + lote));

		return new LoteVenda(lote, new EventoIdentificador(evento.getIdentificador()), entidadeJpa.getQuantidade(),
				new Dinheiro(entidadeJpa.getPreco()),
				entidadeJpa.getVigenciaInicio().atZone(FUSO).toInstant(),
				entidadeJpa.getVigenciaFim().atZone(FUSO).toInstant(), entidadeJpa.isEncerrado());
	}

	@Override
	public PeriodoEvento buscarPeriodo(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		var entidadeJpa = repositorioJpa.findById(evento.toString())
				.orElseThrow(() -> new NoSuchElementException("Não existe evento com o identificador " + evento));

		return new PeriodoEvento(entidadeJpa.getInicio().atZone(FUSO).toInstant(),
				entidadeJpa.getTermino().atZone(FUSO).toInstant(), FUSO);
	}

	@Override
	public boolean existeCupom(CupomCodigo cupom, EventoIdentificador evento) {
		Objects.requireNonNull(cupom);

		return repositorioJpa.buscarCupomDoEvento(cupom.toString(), evento.toString()).isPresent();
	}

	@Override
	public CupomVenda buscarCupom(CupomCodigo cupom, EventoIdentificador evento) {
		Objects.requireNonNull(cupom);

		var entidadeJpa = repositorioJpa.buscarCupomDoEvento(cupom.toString(), evento.toString())
				.orElseThrow(() -> new NoSuchElementException("Não existe cupom com o código " + cupom));

		var tipo = switch (entidadeJpa.getTipoDesconto()) {
			case VALOR -> TipoDesconto.VALOR_FIXO;
			case PERCENTUAL -> TipoDesconto.PERCENTUAL;
		};
		var valor = tipo == TipoDesconto.VALOR_FIXO ? entidadeJpa.getValorDesconto()
				: entidadeJpa.getPercentualDesconto();
		var disponiveis = entidadeJpa.getLimiteDeUsos() - entidadeJpa.getUsos();

		return new CupomVenda(cupom, tipo, Objects.requireNonNullElse(valor, BigDecimal.ZERO), entidadeJpa.isAtivo(),
				entidadeJpa.getVigenciaInicio().atZone(FUSO).toInstant(), entidadeJpa.getVigenciaFim().atZone(FUSO).toInstant(), disponiveis);
	}
}
