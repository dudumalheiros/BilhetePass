package school.cesar.bilhetepass.infraestrutura.eventos.patrocinador;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Cnpj;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorServico;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.spi.IPatrocinadorRepositorio;

public class PatrocinadorRepositorio
		extends AgregadoRepositorioAbstrato<PatrocinadorIdentificador, Patrocinador, Long, PatrocinadorJpa>
		implements IPatrocinadorRepositorio {
	private final IPatrocinadorRepositorioJpa repositorioJpa;

	public PatrocinadorRepositorio(IPatrocinadorRepositorioJpa repositorioJpa) {
		super(repositorioJpa, PatrocinadorServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected PatrocinadorJpa paraJpa(Patrocinador agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new PatrocinadorJpa(identificador, agregado.getRazaoSocial(), agregado.getNomeFantasia(),
				agregado.getCnpj().toString(), agregado.getCota(), agregado.getSite().orElse(null), agregado.isAtivo());
	}

	@Override
	protected Patrocinador paraAgregado(PatrocinadorJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new PatrocinadorIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new Patrocinador(Optional.of(identificador), agregadoJpa.getRazaoSocial(),
				agregadoJpa.getNomeFantasia(), new Cnpj(agregadoJpa.getCnpj()), agregadoJpa.getCota(),
				Optional.ofNullable(agregadoJpa.getSite()), agregadoJpa.isAtivo());
	}

	@Override
	protected Long paraIdentificadorJpa(PatrocinadorIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				PatrocinadorServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(PatrocinadorIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(PatrocinadorIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorCnpj(Cnpj cnpj, Optional<PatrocinadorIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(cnpj);
		Objects.requireNonNull(identificadorIgnorado);

		var ignorado = identificadorIgnorado.flatMap(PatrocinadorRepositorio::converter).orElse(null);
		return repositorioJpa.existePorCnpj(cnpj.toString(), ignorado);
	}
}
