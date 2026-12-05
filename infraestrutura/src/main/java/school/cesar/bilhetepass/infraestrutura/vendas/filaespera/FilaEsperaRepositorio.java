package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.filaespera.spi.IFilaEsperaRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

@org.springframework.transaction.annotation.Transactional
public class FilaEsperaRepositorio
		extends AgregadoRepositorioAbstrato<FilaEsperaIdentificador, FilaEspera, Long, FilaEsperaJpa>
		implements IFilaEsperaRepositorio {
	private final IFilaEsperaRepositorioJpa repositorioJpa;

	@org.springframework.beans.factory.annotation.Autowired
	private school.cesar.bilhetepass.infraestrutura.eventos.evento.@org.jspecify.annotations.Nullable MovimentacaoOferta oferta;

	@Override
	public FilaEspera incluir(FilaEspera entrada) {
		if (oferta != null) oferta.validarFila(entrada.getLote().toString(), false);
		return super.incluir(entrada);
	}

	@Override
	public void alterar(FilaEspera entrada) {
		if (oferta != null && entrada.getSituacao() == school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera.OFERTADA)
			oferta.validarFila(entrada.getLote().toString(), true);
		super.alterar(entrada);
	}

	public FilaEsperaRepositorio(IFilaEsperaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, FilaEsperaServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected FilaEsperaJpa paraJpa(FilaEspera agregado) {
		Objects.requireNonNull(agregado);

		return new FilaEsperaJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				agregado.getComprador(), agregado.getLote().toString(), agregado.getEntradaEm(),
				agregado.getSituacao(), agregado.getOfertaVenceEm().orElse(null));
	}

	@Override
	protected FilaEspera paraAgregado(FilaEsperaJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		var identificador = new FilaEsperaIdentificador(
				Objects.requireNonNull(entidadeJpa.getIdentificador()).toString());

		return new FilaEspera(Optional.of(identificador), entidadeJpa.getComprador(),
				new LoteIdentificador(entidadeJpa.getLote()), entidadeJpa.getEntradaEm(), entidadeJpa.getSituacao(),
				Optional.ofNullable(entidadeJpa.getOfertaVenceEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = FilaEsperaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(FilaEsperaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existeAtivaPorCompradorELote(String comprador, LoteIdentificador lote) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(lote);

		return repositorioJpa.existeAtivaPorCompradorELote(comprador, lote.toString());
	}

	@Override
	public boolean existeAguardandoPorLote(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		return repositorioJpa.existeAguardandoPorLote(lote.toString());
	}

	@Override
	public FilaEspera buscarPrimeiraAguardandoPorLote(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		return repositorioJpa.buscarPrimeiraAguardandoPorLote(lote.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe entrada aguardando na fila de espera do lote " + lote));
	}

	@Override
	public int contarAtivasAnteriores(FilaEspera agregado) {
		Objects.requireNonNull(agregado);

		return repositorioJpa.contarAtivasAnteriores(agregado.getLote().toString(), agregado.getEntradaEm());
	}

	@Override
	public int contarOfertasAtivasPorLote(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		return repositorioJpa.contarOfertasAtivasPorLote(lote.toString());
	}

	@Override
	public List<FilaEsperaIdentificador> listarOfertasVencidas(Instant agora) {
		Objects.requireNonNull(agora);

		return repositorioJpa.listarIdentificadoresDeOfertasVencidas(agora).stream()
				.map(identificador -> new FilaEsperaIdentificador(identificador.toString())).toList();
	}
}
