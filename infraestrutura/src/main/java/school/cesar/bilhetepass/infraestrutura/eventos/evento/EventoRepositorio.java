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
	@org.springframework.beans.factory.annotation.Autowired
	private dev.sauloaraujo.d5.framework.dominio.spi.@org.jspecify.annotations.Nullable ISegurancaServico seguranca;

	public EventoRepositorio(IEventoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, EventoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected EventoJpa paraJpa(Evento agregado) {
		Objects.requireNonNull(agregado);

		var lotes = agregado.getLotes().stream().map(EventoRepositorio::paraJpa).toList();
		var cupons = agregado.getCupons().stream().map(EventoRepositorio::paraJpa).toList();

		var j = new EventoJpa(agregado.getIdentificador().orElseThrow().toString(), agregado.getNome(),
				agregado.getDescricao(), agregado.getCategoria(), agregado.getClassificacaoEtaria(),
				agregado.getLocal().toString(), agregado.getInicio(), agregado.getTermino(), agregado.getSituacao(),
				lotes, cupons);
		j.cota = agregado.getCotaCortesias();
		j.emitidas = agregado.getCortesiasEmitidas();
		agregado.getTipos().forEach(t -> j.tipos.put(t.codigo(), t.nome()));
		var existente = repositorioJpa.findById(j.getIdentificador());
		if (existente.isPresent()) {
			j.definirOrganizador(existente.orElseThrow().getOrganizador());
		} else if (seguranca != null) {
			j.definirOrganizador(seguranca.getUsuario());
		}
		return j;
	}

	private static LoteJpa paraJpa(Lote lote) {
		var j = new LoteJpa(lote.getIdentificador().orElseThrow().toString(), lote.getNome(), lote.getQuantidade(),
				lote.getPreco().getValor(), lote.getVigencia().getInicio(), lote.getVigencia().getFim());
		j.tipo = lote.getCodigoTipo();
		j.encerrado = lote.isEncerrado();
		return j;
	}

	private static CupomJpa paraJpa(Cupom cupom) {
		var j = new CupomJpa(cupom.getIdentificador().orElseThrow().toString(), cupom.getTipoDesconto(),
				cupom.getValorDesconto().map(Dinheiro::getValor).orElse(null),
				cupom.getPercentualDesconto().orElse(null), cupom.getLimiteDeUsos(), cupom.getUsos(),
				cupom.getVigencia().getInicio(), cupom.getVigencia().getFim());
		j.ativo = cupom.isAtivo();
		return j;
	}

	@Override
	protected Evento paraAgregado(EventoJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		var lotes = entidadeJpa.getLotes().stream().map(EventoRepositorio::paraAgregado).toList();
		var cupons = entidadeJpa.getCupons().stream().map(EventoRepositorio::paraAgregado).toList();

		var tipos = new java.util.LinkedHashMap<>(entidadeJpa.tipos);
		lotes.forEach(l -> tipos.putIfAbsent(l.getCodigoTipo(), l.getCodigoTipo()));
		return Evento.reconstituir(new EventoIdentificador(entidadeJpa.getIdentificador()), entidadeJpa.getNome(),
				entidadeJpa.getDescricao(), entidadeJpa.getCategoria(), entidadeJpa.getClassificacaoEtaria(),
				new LocalIdentificador(entidadeJpa.getLocal()), entidadeJpa.getInicio(), entidadeJpa.getTermino(),
				Optional.of(entidadeJpa.getSituacao()), Optional.of(lotes), Optional.of(cupons), tipos.entrySet().stream().map(t -> new school.cesar.bilhetepass.dominio.eventos.evento.TipoIngresso(t.getKey(),t.getValue())).toList(), entidadeJpa.cota, entidadeJpa.emitidas);
	}

	private static Lote paraAgregado(LoteJpa entidadeJpa) {
		return Lote.reconstituir(new LoteIdentificador(entidadeJpa.getIdentificador()), entidadeJpa.getNome(),
				entidadeJpa.getQuantidade(), new Dinheiro(entidadeJpa.getPreco()),
				new Periodo(entidadeJpa.getVigenciaInicio(), entidadeJpa.getVigenciaFim()), entidadeJpa.tipo, entidadeJpa.encerrado);
	}

	private static Cupom paraAgregado(CupomJpa entidadeJpa) {
		return Cupom.reconstituir(new CupomCodigo(entidadeJpa.getCodigo()), entidadeJpa.getTipoDesconto(),
				Optional.ofNullable(entidadeJpa.getValorDesconto()).map(Dinheiro::new),
				Optional.ofNullable(entidadeJpa.getPercentualDesconto()), entidadeJpa.getLimiteDeUsos(),
				Optional.of(entidadeJpa.getUsos()),
				new Periodo(entidadeJpa.getVigenciaInicio(), entidadeJpa.getVigenciaFim()), entidadeJpa.isAtivo());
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
	public Optional<Cupom> buscarCupomPorCodigo(EventoIdentificador evento, CupomCodigo codigo) {
		Objects.requireNonNull(codigo);

		return repositorioJpa.buscarCupomDoEvento(codigo.toString(), evento.toString()).map(EventoRepositorio::paraAgregado);
	}
}
