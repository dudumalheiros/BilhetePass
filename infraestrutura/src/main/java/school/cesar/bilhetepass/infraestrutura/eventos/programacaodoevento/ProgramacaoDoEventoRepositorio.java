package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.Apresentacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.GradeProgramacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEvento;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEventoServico;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.spi.IProgramacaoDoEventoRepositorio;

public class ProgramacaoDoEventoRepositorio extends
		AgregadoRepositorioAbstrato<EventoIdentificador, ProgramacaoDoEvento, GradeProgramacaoJpaId, GradeProgramacaoJpa>
		implements IProgramacaoDoEventoRepositorio {
	private final IProgramacaoDoEventoRepositorioJpa repositorioJpa;

	public ProgramacaoDoEventoRepositorio(IProgramacaoDoEventoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ProgramacaoDoEventoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public ProgramacaoDoEvento incluir(ProgramacaoDoEvento agregado) {
		Objects.requireNonNull(agregado);

		gravar(agregado);
		return buscarPorIdentificador(agregado.evento());
	}

	@Override
	public void alterar(ProgramacaoDoEvento agregado) {
		Objects.requireNonNull(agregado);

		gravar(agregado);
	}

	private void gravar(ProgramacaoDoEvento agregado) {
		var versoes = new ArrayList<GradeProgramacaoJpa>();
		versoes.add(paraJpa(agregado));
		agregado.publicada().ifPresent(grade -> versoes.add(paraJpa(agregado.evento(), TipoGrade.PUBLICADA, grade)));
		repositorioJpa.substituir(agregado.evento().toString(), versoes);
	}

	@Override
	public ProgramacaoDoEvento buscarPorIdentificador(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		var versoes = repositorioJpa.buscarVersoes(identificador.toString());
		var rascunho = versao(versoes, TipoGrade.RASCUNHO).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ProgramacaoDoEventoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
		return montar(rascunho, versao(versoes, TipoGrade.PUBLICADA));
	}

	@Override
	public void excluir(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		repositorioJpa.excluirVersoes(identificador.toString());
	}

	private static Optional<GradeProgramacaoJpa> versao(List<GradeProgramacaoJpa> versoes, TipoGrade tipo) {
		return versoes.stream().filter(v -> v.getTipo() == tipo).findFirst();
	}

	@Override
	protected GradeProgramacaoJpa paraJpa(ProgramacaoDoEvento agregado) {
		Objects.requireNonNull(agregado);

		return paraJpa(agregado.evento(), TipoGrade.RASCUNHO, agregado.rascunho());
	}

	private static GradeProgramacaoJpa paraJpa(EventoIdentificador evento, TipoGrade tipo, GradeProgramacao grade) {
		var apresentacoes = grade.apresentacoes().stream()
				.map(a -> new ApresentacaoJpa(a.codigo(), a.nome(), a.palco(), a.inicio(), a.fim(), a.cancelada()))
				.toList();
		return new GradeProgramacaoJpa(evento.toString(), tipo, grade.palcos(), apresentacoes);
	}

	@Override
	protected ProgramacaoDoEvento paraAgregado(GradeProgramacaoJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		var publicada = repositorioJpa
				.findById(new GradeProgramacaoJpaId(entidadeJpa.getEvento(), TipoGrade.PUBLICADA));
		return montar(entidadeJpa, publicada);
	}

	private static ProgramacaoDoEvento montar(GradeProgramacaoJpa rascunho, Optional<GradeProgramacaoJpa> publicada) {
		return new ProgramacaoDoEvento(new EventoIdentificador(rascunho.getEvento()), paraGrade(rascunho),
				publicada.map(ProgramacaoDoEventoRepositorio::paraGrade));
	}

	private static GradeProgramacao paraGrade(GradeProgramacaoJpa entidadeJpa) {
		var apresentacoes = entidadeJpa.getApresentacoes().stream()
				.map(a -> new Apresentacao(a.getCodigo(), a.getNome(), a.getPalco(), a.getInicio(), a.getFim(),
						a.isCancelada()))
				.toList();
		return new GradeProgramacao(List.copyOf(entidadeJpa.getPalcos()), apresentacoes);
	}

	@Override
	protected GradeProgramacaoJpaId paraIdentificadorJpa(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return new GradeProgramacaoJpaId(identificador.toString(), TipoGrade.RASCUNHO);
	}
}
