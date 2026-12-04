package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.eventos.evento.Cupom;
import school.cesar.bilhetepass.dominio.eventos.evento.CupomCodigo;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Lote;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Periodo;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;

public class EventoRepositorio extends AgregadoRepositorioAbstrato<EventoIdentificador, Evento, String, EventoJpa>
		implements IEventoRepositorio {
	private final IEventoRepositorioJpa repositorioJpa;

	public EventoRepositorio(IEventoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, EventoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected EventoJpa paraJpa(Evento agregado) {
		Objects.requireNonNull(agregado);

		var lotes = agregado.getLotes().stream().map(EventoRepositorio::paraJpa).toList();
		var cupons = agregado.getCupons().stream().map(EventoRepositorio::paraJpa).toList();

		return new EventoJpa(agregado.getIdentificador().orElseThrow().toString(), agregado.getNome(),
				agregado.getDescricao(), agregado.getCategoria(), agregado.getClassificacaoEtaria(),
				agregado.getLocal().toString(), agregado.getInicio(), agregado.getTermino(), agregado.getSituacao(),
				lotes, cupons);
	}

	private static LoteJpa paraJpa(Lote lote) {
		return new LoteJpa(lote.getIdentificador().orElseThrow().toString(), lote.getNome(), lote.getQuantidade(),
				lote.getPreco().getValor(), lote.getVigencia().getInicio(), lote.getVigencia().getFim());
	}

	private static CupomJpa paraJpa(Cupom cupom) {
		return new CupomJpa(cupom.getIdentificador().orElseThrow().toString(), cupom.getTipoDesconto(),
				cupom.getValorDesconto().map(Dinheiro::getValor).orElse(null),
				cupom.getPercentualDesconto().orElse(null), cupom.getLimiteDeUsos(), cupom.getUsos(),
				cupom.getVigencia().getInicio(), cupom.getVigencia().getFim());
	}

	@Override
	protected Evento paraAgregado(EventoJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		var lotes = entidadeJpa.getLotes().stream().map(EventoRepositorio::paraAgregado).toList();
		var cupons = entidadeJpa.getCupons().stream().map(EventoRepositorio::paraAgregado).toList();

		return new Evento(new EventoIdentificador(entidadeJpa.getIdentificador()), entidadeJpa.getNome(),
				entidadeJpa.getDescricao(), entidadeJpa.getCategoria(), entidadeJpa.getClassificacaoEtaria(),
				new LocalIdentificador(entidadeJpa.getLocal()), entidadeJpa.getInicio(), entidadeJpa.getTermino(),
				Optional.of(entidadeJpa.getSituacao()), Optional.of(lotes), Optional.of(cupons));
	}

	private static Lote paraAgregado(LoteJpa entidadeJpa) {
		return new Lote(new LoteIdentificador(entidadeJpa.getIdentificador()), entidadeJpa.getNome(),
				entidadeJpa.getQuantidade(), new Dinheiro(entidadeJpa.getPreco()),
				new Periodo(entidadeJpa.getVigenciaInicio(), entidadeJpa.getVigenciaFim()));
	}

	private static Cupom paraAgregado(CupomJpa entidadeJpa) {
		return new Cupom(new CupomCodigo(entidadeJpa.getCodigo()), entidadeJpa.getTipoDesconto(),
				Optional.ofNullable(entidadeJpa.getValorDesconto()).map(Dinheiro::new),
				Optional.ofNullable(entidadeJpa.getPercentualDesconto()), entidadeJpa.getLimiteDeUsos(),
				Optional.of(entidadeJpa.getUsos()),
				new Periodo(entidadeJpa.getVigenciaInicio(), entidadeJpa.getVigenciaFim()));
	}

	@Override
	protected String paraIdentificadorJpa(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return identificador.toString();
	}

	@Override
	public boolean existePorNome(String nome, Optional<EventoIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(identificadorIgnorado);

		return repositorioJpa.existePorNome(nome,
				identificadorIgnorado.map(EventoIdentificador::toString).orElse(null));
	}

	@Override
	public Optional<Lote> buscarLotePorIdentificador(LoteIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return repositorioJpa.buscarLotePorIdentificador(identificador.toString())
				.map(EventoRepositorio::paraAgregado);
	}

	@Override
	public Optional<Cupom> buscarCupomPorCodigo(CupomCodigo codigo) {
		Objects.requireNonNull(codigo);

		return repositorioJpa.buscarCupomPorCodigo(codigo.toString()).map(EventoRepositorio::paraAgregado);
	}
}
