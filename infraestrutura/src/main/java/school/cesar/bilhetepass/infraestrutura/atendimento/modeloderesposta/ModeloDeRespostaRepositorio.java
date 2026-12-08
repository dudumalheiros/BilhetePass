package school.cesar.bilhetepass.infraestrutura.atendimento.modeloderesposta;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaServico;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.spi.IModeloDeRespostaRepositorio;

public class ModeloDeRespostaRepositorio
		extends AgregadoRepositorioAbstrato<ModeloDeRespostaIdentificador, ModeloDeResposta, Long, ModeloDeRespostaJpa>
		implements IModeloDeRespostaRepositorio {
	private final IModeloDeRespostaRepositorioJpa repositorioJpa;

	public ModeloDeRespostaRepositorio(IModeloDeRespostaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ModeloDeRespostaServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected ModeloDeRespostaJpa paraJpa(ModeloDeResposta agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new ModeloDeRespostaJpa(identificador, agregado.getTitulo(), agregado.getTipo(), agregado.getTexto(),
				agregado.isAtivo());
	}

	@Override
	protected ModeloDeResposta paraAgregado(ModeloDeRespostaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new ModeloDeRespostaIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new ModeloDeResposta(Optional.of(identificador), agregadoJpa.getTitulo(), agregadoJpa.getTipo(),
				agregadoJpa.getTexto(), agregadoJpa.isAtivo());
	}

	@Override
	protected Long paraIdentificadorJpa(ModeloDeRespostaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ModeloDeRespostaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(ModeloDeRespostaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ModeloDeRespostaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorTitulo(String titulo, Optional<ModeloDeRespostaIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(identificadorIgnorado);

		var ignorado = identificadorIgnorado.flatMap(ModeloDeRespostaRepositorio::converter).orElse(null);
		return repositorioJpa.existePorTitulo(titulo, ignorado);
	}
}
